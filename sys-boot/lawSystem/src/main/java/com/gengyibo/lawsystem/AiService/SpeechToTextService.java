package com.gengyibo.lawsystem.AiService;

import com.alibaba.dashscope.audio.asr.recognition.Recognition;
import com.alibaba.dashscope.audio.asr.recognition.RecognitionParam;
import com.alibaba.dashscope.audio.asr.recognition.RecognitionResult;
import com.alibaba.dashscope.common.ResultCallback;
import com.alibaba.dashscope.utils.Constants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import java.nio.ByteBuffer;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Service
public class SpeechToTextService {
    @Value("${aliyun.asr.api-key}")
    private String apiKey;

    static {
        Constants.baseWebsocketApiUrl = "wss://dashscope.aliyuncs.com/api-ws/v1/inference";
    }

    private Recognition recognizer;
    private ThreadPoolExecutor executor;
    private volatile boolean isRecording = false;

    public Flux<String> realtimeMicrophoneRecognition() {
        Sinks.Many<String> sink = Sinks.many().unicast().onBackpressureBuffer();
        RecognitionParam param = RecognitionParam.builder()
                .model("fun-asr-realtime")
                .apiKey(apiKey.trim())
                .format("pcm")
                .sampleRate(16000)
                .build();
        Recognition recognizer = new Recognition();

        ResultCallback<RecognitionResult> callback = new ResultCallback<RecognitionResult>() {
            @Override
            public void onEvent(RecognitionResult result) {
                try {
                    String text = result.getSentence().getText();
                    if (result.isSentenceEnd()) {
                        sink.tryEmitNext("【最终】" + text + "\n");
                    } else {
                        sink.tryEmitNext("【实时】" + text + "\n");
                    }
                } catch (Exception e) {
                    sink.tryEmitNext("解析异常：" + e.getMessage() + "\n");
                }
            }

            @Override
            public void onComplete() {
                sink.tryEmitNext("✅ 语音识别结束\n");
                sink.tryEmitComplete();
            }

            @Override
            public void onError(Exception e) {
                sink.tryEmitNext("❌ 识别错误：" + e.getMessage() + "\n");
                sink.tryEmitComplete();
            }
        };

        ThreadPoolExecutor executor = new ThreadPoolExecutor(1, 1,
                60L, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
        executor.submit(() -> {
            try {
                recognizer.call(param, callback);
                recognizer.stop();
            } catch (Exception e) {
                e.printStackTrace();
                sink.tryEmitNext("麦克风异常：" + e.getMessage() + "\n");
                sink.tryEmitComplete();
            } finally {
                try {
                    recognizer.stop();
                } catch (Exception ignored) {}
                executor.shutdown();
            }
        });
        return sink.asFlux();
    }

    public void startRecognition(String userId, java.util.function.Consumer<String> resultCallback) {
        RecognitionParam param = RecognitionParam.builder()
                .model("fun-asr-realtime")
                .apiKey(apiKey.trim())
                .format("pcm")
                .sampleRate(16000)
                .build();
        recognizer = new Recognition();
        isRecording = true;

        ResultCallback<RecognitionResult> callback = new ResultCallback<RecognitionResult>() {
            @Override
            public void onEvent(RecognitionResult result) {
                try {
                    String text = result.getSentence().getText();
                    if (result.isSentenceEnd()) {
                        resultCallback.accept("【最终】" + text);
                    } else {
                        resultCallback.accept("【实时】" + text);
                    }
                } catch (Exception e) {
                    resultCallback.accept("解析异常：" + e.getMessage());
                }
            }

            @Override
            public void onComplete() {
                resultCallback.accept("✅ 语音识别结束");
            }

            @Override
            public void onError(Exception e) {
                resultCallback.accept("❌ 识别错误：" + e.getMessage());
            }
        };

        // 修复：线程池复用，不重复创建
        if (executor == null || executor.isShutdown()) {
            executor = new ThreadPoolExecutor(1, 1,
                    60L, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
        }

        executor.submit(() -> {
            try {
                recognizer.call(param, callback);
            } catch (Exception e) {
                e.printStackTrace();
                resultCallback.accept("语音识别服务异常：" + e.getMessage());
            }
        });
    }

    public void processAudioData(byte[] audioData) {
        if (recognizer != null && isRecording) {
            try {
                ByteBuffer buffer = ByteBuffer.wrap(audioData);
                recognizer.sendAudioFrame(buffer);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void stopRecognition() {
        isRecording = false;
        try {
            if (recognizer != null) {
                recognizer.stop();
                recognizer = null;
            }
            if (executor != null && !executor.isShutdown()) {
                executor.shutdown();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
