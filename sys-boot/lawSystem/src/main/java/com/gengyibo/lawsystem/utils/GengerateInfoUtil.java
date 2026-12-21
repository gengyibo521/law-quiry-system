package com.gengyibo.lawsystem.utils;

import com.gengyibo.lawsystem.AiService.VectorUpdateService;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerDetail;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerExperience;
import com.gengyibo.lawsystem.utils.SpringBeanUtil;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 律师信息档案生成/删除工具类
 * 功能：1.生成律师档案至classpath:lawerInfo/[id].txt 2.根据ID删除对应档案文件
 * SpringBoot3.2.5 适配，文件存在则覆盖
 */
public class GengerateInfoUtil {
    // 档案存储基础路径（相对于项目根目录）
    private static final String BASE_PATH = "/lawSystem/src/main/resources/lawerInfo/";

    /**
     * 生成律师信息档案TXT文件，存入classpath:lawerInfo/，文件存在则覆盖
     * @param lawyerDetail 律师详情实体（入参）
     * @return 生成的文件相对路径 如：lawerInfo/6.txt
     */
    public static String generateInfo(LawyerDetail lawyerDetail) {
        // 1. 基础判空
        if (lawyerDetail == null || lawyerDetail.getId() == null) {
            throw new IllegalArgumentException("律师 ID 和详情数据不能为空");
        }
        Integer lawyerId = lawyerDetail.getId();
        String fileName = lawyerId + ".txt";
        String fileRelativePath = BASE_PATH + fileName;

        try {
            // 2. 使用项目根目录构建相对路径
            String projectRoot = System.getProperty("user.dir");
            File lawerInfoDir = new File(projectRoot, BASE_PATH);

            // 确保目录存在
            if (!lawerInfoDir.exists()) {
                lawerInfoDir.mkdirs();
                System.out.println("📁 创建目录：" + lawerInfoDir.getAbsolutePath());
            }

            // 创建文件对象
            File file = new File(lawerInfoDir, fileName);
            System.out.println("📄 准备生成文件：" + file.getAbsolutePath());

            // 3. 拼接档案内容（按指定格式，空值替换为"空"）
            String content = buildFileContent(lawyerDetail);
            System.out.println("📝 档案内容长度：" + content.length());

            // 4. 检查文件是否存在（判断是否需要删除旧向量）
            boolean fileExisted = file.exists();
            
            // 5. 写入文件（覆盖原有内容，UTF-8 编码）
            try (FileWriter writer = new FileWriter(file, false)) {
                writer.write(content);
                writer.flush();
            }
            System.out.println("✅ 文件写入成功：" + file.getAbsolutePath());

            // 6. 异步更新向量数据库（独立线程执行，避免影响主线程）
            new Thread(() -> {
                try {
                    VectorUpdateService vectorUpdateService = SpringBeanUtil.getBean(VectorUpdateService.class);
                    // 6.1 只有当文件原本存在时，才删除旧的向量数据
                    if (fileExisted) {
                        vectorUpdateService.deleteVector("0", fileName);
                        System.out.println("✅ 旧向量数据删除成功：" + fileName);
                    } else {
                        System.out.println("ℹ️  文件为新创建，无需删除旧向量数据：" + fileName);
                    }
                    // 6.2 添加新的向量数据
                    vectorUpdateService.updateFileVector("0", fileName, file.getAbsolutePath());
                    System.out.println("✅ 向量数据库更新成功：" + fileName);
                } catch (Exception e) {
                    System.err.println("❌ 向量数据库更新失败：" + e.getMessage());
                }
            }).start();

        } catch (IOException e) {
            System.err.println("❌ 生成失败，详细信息：");
            e.printStackTrace();
            throw new RuntimeException("生成律师档案失败：" + e.getMessage(), e);
        }
        return fileRelativePath;
    }

    /**
     * 按指定格式拼接律师档案的文本内容，处理所有空值
     * @param lawyerDetail 律师详情
     * @return 拼接好的档案内容
     */
    private static String buildFileContent(LawyerDetail lawyerDetail) {
        StringBuilder sb = new StringBuilder();
        // 基础档案信息
        sb.append("律师档案\n");
        sb.append("姓名：").append(getValue(lawyerDetail.getLawyerName())).append("\n");
        sb.append("id：").append(lawyerDetail.getId()).append("\n");
        sb.append("律所：").append(getValue(lawyerDetail.getLawFirm())).append("\n");
        sb.append("地区：").append(getValue(lawyerDetail.getArea())).append("\n");
        sb.append("执业年限：").append(getValue(lawyerDetail.getPracticeYear())).append(" 年\n");
        // 擅长领域：英文逗号替换为中文顿号
        sb.append("擅长领域：").append(getValue(lawyerDetail.getExpertise()).replace(",", "、")).append("\n");
        sb.append("个人简介：").append(getValue(lawyerDetail.getIntroduction())).append("\n");
        sb.append("联系电话：").append(getValue(lawyerDetail.getContactInfo())).append("\n");
        // 评分 + 评价数 组合
        sb.append("评分：").append(getValue(lawyerDetail.getRating())).append(" 分（")
                .append(getValue(lawyerDetail.getReviewCount())).append(" 条评价）\n");

        // 执业经历模块
        sb.append("【执业经历】\n");
        List<LawyerExperience> experienceList = lawyerDetail.getExperience();
        if (experienceList == null || experienceList.isEmpty()) {
            sb.append("空\n");
            return sb.toString();
        }
        // 遍历经历，格式化时间（yyyy-MM-dd → yyyy-MM），清理冗余内容
        for (LawyerExperience exp : experienceList) {
            // ✅ 修复 StringIndexOutOfBoundsException
            String startStr = formatDateToYearMonth(exp.getStartTime());
            String endStr = formatDateToYearMonth(exp.getEndTime());

            // 清理示例中的冗余"喜喜"，并处理空值
            String expContent = getValue(exp.getExperienceContent()).replace("喜喜", "").trim();
            sb.append(startStr).append(" 至 ").append(endStr).append("：").append(expContent).append("\n");
        }
        return sb.toString();
    }

    /**
     * 通用空值处理工具方法：null/空字符串替换为"空"
     * @param obj 待处理对象（支持字符串、数字、BigDecimal等）
     * @return 处理后的字符串
     */
    private static String getValue(Object obj) {
        if (obj == null || "".equals(obj.toString().trim())) {
            return "空";
        }
        return obj.toString().trim();
    }

    /**
     * 格式化 LocalDate 为 yyyy-MM 格式
     * @param date 日期对象
     * @return 格式化后的字符串（yyyy-MM），如果为 null 则返回"空"
     */
    private static String formatDateToYearMonth(LocalDate date) {
        if (date == null) {
            return "空";
        }
        try {
            // 格式化为 yyyy-MM-dd
            String dateStr = date.toString();
            // 检查长度是否足够截取
            if (dateStr.length() >= 7) {
                return dateStr.substring(0, 7);
            }
            return dateStr;
        } catch (Exception e) {
            System.err.println("日期格式化失败：" + date);
            e.printStackTrace();
            return "空";
        }
    }
    /**
     * 根据律师 ID 删除 classpath:lawerInfo/下的对应 TXT 档案
     * @param lawyerId 律师 ID
     * @return true-删除成功/文件不存在；false-删除失败
     */
    public static boolean deleteLawyerFile(Integer lawyerId) {
        // 1. 判空
        if (lawyerId == null) {
            throw new IllegalArgumentException("律师 ID 不能为空");
        }
        String fileName = lawyerId + ".txt";

        try {
            // 2. 使用与 generateInfo 相同的路径定位方式
            String projectRoot = System.getProperty("user.dir");
            File lawerInfoDir = new File(projectRoot, BASE_PATH);

            // 检查目录是否存在
            if (!lawerInfoDir.exists()) {
                System.out.println("📁 目录不存在：" + lawerInfoDir.getAbsolutePath());
                // 目录不存在，也要删除向量数据
                VectorUpdateService vectorUpdateService = SpringBeanUtil.getBean(VectorUpdateService.class);
                vectorUpdateService.deleteVectorByFilename("0", fileName);
                System.out.println("✅ 向量数据库删除成功：" + fileName);
                return true; // 目录都不存在，文件肯定不存在
            }

            // 3. 创建文件对象
            File file = new File(lawerInfoDir, fileName);

            // 4. 检查文件是否存在
            if (!file.exists()) {
                System.out.println("📄 文件不存在：" + file.getAbsolutePath());
                // 文件不存在，也要删除向量数据
                VectorUpdateService vectorUpdateService = SpringBeanUtil.getBean(VectorUpdateService.class);
                vectorUpdateService.deleteVector("0", fileName);
                System.out.println("✅ 向量数据库删除成功：" + fileName);
                return true; // 文件不存在，视为删除成功
            }

            // 5. 删除文件
            boolean deleted = file.delete();
            if (deleted) {
                System.out.println("✅ 删除成功：" + file.getAbsolutePath());
                // 6. 异步删除向量数据库中的数据（独立线程执行，避免影响主线程）
                new Thread(() -> {
                    try {
                        VectorUpdateService vectorUpdateService = SpringBeanUtil.getBean(VectorUpdateService.class);
                        vectorUpdateService.deleteVector("0", fileName);
                        System.out.println("✅ 向量数据库删除成功：" + fileName);
                    } catch (Exception e) {
                        System.err.println("❌ 向量数据库删除失败：" + e.getMessage());
                    }
                }).start();
            } else {
                System.err.println("❌ 删除失败：" + file.getAbsolutePath());
            }
            return deleted;

        } catch (Exception e) {
            System.err.println("❌ 删除律师档案失败，详细信息：");
            e.printStackTrace();
            throw new RuntimeException("删除律师档案失败：" + e.getMessage(), e);
        }
    }


}
