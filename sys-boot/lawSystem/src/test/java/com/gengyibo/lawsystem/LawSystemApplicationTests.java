package com.gengyibo.lawsystem;



import com.gengyibo.lawsystem.AiService.VectorUpdateService;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerDetail;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerExperience;
import com.gengyibo.lawsystem.utils.GengerateInfoUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@SpringBootTest
class LawSystemApplicationTests {

    @Autowired
    private VectorUpdateService vectorUpdateService;



   @Test
    void test() {
        // =============================================
        // 1. 完整构造律师数据（ID=7）
        // =============================================
        LawyerDetail lawyer = new LawyerDetail();
        lawyer.setId(7);
        lawyer.setLawyerName("陈律师");
        lawyer.setLawFirm("深圳华商律师事务所");
        lawyer.setArea("广东省深圳市");
        lawyer.setPracticeYear(8);
        lawyer.setExpertise("合同纠纷,婚姻家庭,公司法,劳动争议");
        lawyer.setIntroduction("专注民商事诉讼，处理案件超300起，经验丰富，胜诉率高。");
        lawyer.setContactInfo("13800000000");
        lawyer.setRating(new BigDecimal("9.6"));
        lawyer.setReviewCount(218);

        // =============================================
        // 2. 构造执业经历（2条）
        // =============================================
        List<LawyerExperience> experienceList = new ArrayList<>();

        // 经历1
        LawyerExperience exp1 = new LawyerExperience();
        exp1.setStartTime(LocalDate.parse("2016-07-01"));
        exp1.setEndTime(LocalDate.parse("2020-12-31"));
        exp1.setExperienceContent("广东广和律师事务所 执业律师");
        experienceList.add(exp1);

        // 经历2
        LawyerExperience exp2 = new LawyerExperience();
        exp2.setStartTime(LocalDate.parse("2021-01-05"));
        exp2.setEndTime(LocalDate.parse("2026-03-12"));
        exp2.setExperienceContent("深圳华商律师事务所 主办律师");
        experienceList.add(exp2);

        // 把经历设置进律师对象
        lawyer.setExperience(experienceList);

        // =============================================
        // 3. 调用工具类生成档案（ID=7）
        // =============================================
        try {
            String filePath = GengerateInfoUtil.generateInfo(lawyer);
            System.out.println("✅ 律师档案生成成功！");
            System.out.println("📄 文件路径：" + filePath);
            System.out.println("🆔 律师ID：7");
        } catch (Exception e) {
            System.err.println("❌ 生成失败：" + e.getMessage());
            e.printStackTrace();
        }
    }


    @Test
    public void testGenJwt() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 10);
        claims.put("username", "itheima");

        String jwt = Jwts.builder().signWith(SignatureAlgorithm.HS256, "aXRjYXN0")
                .addClaims(claims)
                .setExpiration(new Date(System.currentTimeMillis() + 12 * 3600 * 1000))
                .compact();

        System.out.println(jwt);
    }
    @Test
    public void testParseJwt() {
        Claims claims = Jwts.parser().setSigningKey("aXRjYXN0")
                .parseClaimsJws("eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MTAsInVzZXJuYW1lIjoiaXRoZWltYSIsImV4cCI6MTc3MzYwOTU2OH0.U2M3eLQa1hyd2ponU5OTQafQybCmB4t1F2AgLsPHboU")
                .getBody();
        System.out.println(claims);
    }


    @Test
    public  void testVectorUpdateService() throws IOException {
//        vectorUpdateService.updateFileVector("1001", "system.txt", "C:\\Users\\Huawei\\Desktop\\system.txt");
        //获取跟路径
        String rootPath = System.getProperty("user.dir");
        System.out.println(rootPath);
        // 构建文件路径
        String filePath = rootPath + "/src/main/resources/lawerInfo/6.txt";
        vectorUpdateService.updateFileVector("0", "6.txt", filePath);
    }

    @Test
    public void testVectorUpdateService1() throws IOException {
//        vectorUpdateService.deleteVector("1001", "6.txt");
        vectorUpdateService.deleteVectorByFilename("0", "6.txt");
    }

}
