package com.gengyibo.lawsystem.AiService;

import com.alibaba.dashscope.audio.tts.SpeechSynthesisResult;
import com.alibaba.dashscope.audio.ttsv2.SpeechSynthesisParam;
import com.alibaba.dashscope.audio.ttsv2.SpeechSynthesisAudioFormat;
import com.alibaba.dashscope.audio.ttsv2.SpeechSynthesizer;
import com.alibaba.dashscope.common.ResultCallback;
import com.alibaba.dashscope.utils.Constants;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CountDownLatch;

@Service
public class TextToSpeechService {

    private static final String model = "cosyvoice-v3-flash";
    private static final String voice = "longhuhu_v3";

    static class TimeUtils {
        private static final DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

        public static String getTimestamp() {
            return LocalDateTime.now().format(formatter);
        }
    }

    public byte[] synthesize(String text) throws Exception {
        Constants.baseWebsocketApiUrl = "wss://dashscope.aliyuncs.com/api-ws/v1/inference";

        CountDownLatch latch = new CountDownLatch(1);
        ByteArrayOutputStream audioBuffer = new ByteArrayOutputStream();
//        System.out.println(TimeUtils.getTimestamp() + " 开始合成，文本: " + text);

        ResultCallback<SpeechSynthesisResult> callback = new ResultCallback<SpeechSynthesisResult>() {
            @Override
            public void onEvent(SpeechSynthesisResult result) {
                if (result.getAudioFrame() != null) {
                    byte[] bytes = new byte[result.getAudioFrame().remaining()];
                    result.getAudioFrame().get(bytes);
                    try {
                        audioBuffer.write(bytes);
//                        System.out.println(TimeUtils.getTimestamp() + " 收到音频数据，累计: " + audioBuffer.size());
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void onComplete() {
//                System.out.println(TimeUtils.getTimestamp() + " 合成完成");
                latch.countDown();
            }

            @Override
            public void onError(Exception e) {
                System.err.println("出现异常：" + e.getMessage());
                latch.countDown();
            }
        };

        // ✅ 正确参数：用枚举指定WAV格式
        SpeechSynthesisParam param = SpeechSynthesisParam.builder()
                .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                .model(model)
                .voice(voice)
                .format(SpeechSynthesisAudioFormat.WAV_24000HZ_MONO_16BIT)
                .build();

        SpeechSynthesizer synthesizer = new SpeechSynthesizer(param, callback);

        try {
            synthesizer.call(text);
            System.out.println(TimeUtils.getTimestamp() + " 等待合成完成...");
            latch.await();
        } finally {
            System.out.println(TimeUtils.getTimestamp() + " 关闭websocket连接");
            synthesizer.getDuplexApi().close(1000, "bye");
        }

        // ✅ 直接返回阿里云生成的标准WAV，无需手动加头
        return audioBuffer.toByteArray();
    }
}
