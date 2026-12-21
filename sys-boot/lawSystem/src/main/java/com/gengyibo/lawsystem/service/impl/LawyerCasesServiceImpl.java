package com.gengyibo.lawsystem.service.impl;

import com.github.pagehelper.PageHelper;
import com.gengyibo.lawsystem.dto.firstPage.LawyerCasesDto;
import com.gengyibo.lawsystem.entity.firstPage.CaseImages;
import com.gengyibo.lawsystem.entity.firstPage.LawyerCases;
import com.gengyibo.lawsystem.mapper.firstPage.CaseImagesMapper;
import com.gengyibo.lawsystem.mapper.firstPage.LawyerCasesMapper;
import com.gengyibo.lawsystem.service.LawyerCasesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LawyerCasesServiceImpl implements LawyerCasesService {

    @Autowired
    private LawyerCasesMapper lawyerCasesMapper;

    @Autowired
    private CaseImagesMapper caseImagesMapper;

    @Override
    @Transactional
    public List<LawyerCasesDto> getLawyerCasesList(LawyerCasesDto lawyerCasesDto) {
        if (lawyerCasesDto.getPageNum() == null) {
            lawyerCasesDto.setPageNum(1);
        }
        if (lawyerCasesDto.getPageSize() == null) {
            lawyerCasesDto.setPageSize(10);
        }
        PageHelper.startPage(lawyerCasesDto.getPageNum(), lawyerCasesDto.getPageSize());
        
        List<LawyerCases> casesList = lawyerCasesMapper.selectByCondition(lawyerCasesDto);
        
        return casesList.stream().map(caseItem -> {
            LawyerCasesDto dto = new LawyerCasesDto();
            dto.setId(caseItem.getId());
            dto.setLawyerId(caseItem.getLawyerId());
            dto.setSysUserInfoId(caseItem.getSysUserInfoId());
            dto.setCaseType(caseItem.getCaseType());
            dto.setTitle(caseItem.getTitle());
            dto.setDescription(caseItem.getDescription());
            dto.setResult(caseItem.getResult());
            dto.setCreateTime(caseItem.getCreateTime());
            dto.setUpdateTime(caseItem.getUpdateTime());
            
            List<CaseImages> images = caseImagesMapper.selectByLawyerCasesId(caseItem.getId());
            dto.setImages(images);
            
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addLawyerCase(LawyerCasesDto lawyerCasesDto) {
        LawyerCases lawyerCases = new LawyerCases();
        lawyerCases.setLawyerId(lawyerCasesDto.getLawyerId());
        lawyerCases.setSysUserInfoId(lawyerCasesDto.getSysUserInfoId());
        lawyerCases.setCaseType(lawyerCasesDto.getCaseType());
        lawyerCases.setTitle(lawyerCasesDto.getTitle());
        lawyerCases.setDescription(lawyerCasesDto.getDescription());
        lawyerCases.setResult(lawyerCasesDto.getResult());
        lawyerCases.setCreateTime(java.time.LocalDateTime.now());
        lawyerCases.setUpdateTime(java.time.LocalDateTime.now());
        
        lawyerCasesMapper.insert(lawyerCases);
        
        if (lawyerCasesDto.getImages() != null && !lawyerCasesDto.getImages().isEmpty()) {
            for (CaseImages image : lawyerCasesDto.getImages()) {
                image.setBizType("case");
                image.setLawyerCasesId(lawyerCases.getId());
                image.setLegalHelpId(null);
                image.setCreateTime(java.time.LocalDateTime.now());
                caseImagesMapper.insert(image);
            }
        }
    }

    @Override
    @Transactional
    public void updateLawyerCase(LawyerCasesDto lawyerCasesDto) {
        LawyerCases lawyerCases = new LawyerCases();
        lawyerCases.setId(lawyerCasesDto.getId());
        lawyerCases.setLawyerId(lawyerCasesDto.getLawyerId());
        lawyerCases.setSysUserInfoId(lawyerCasesDto.getSysUserInfoId());
        lawyerCases.setCaseType(lawyerCasesDto.getCaseType());
        lawyerCases.setTitle(lawyerCasesDto.getTitle());
        lawyerCases.setDescription(lawyerCasesDto.getDescription());
        lawyerCases.setResult(lawyerCasesDto.getResult());
        lawyerCases.setUpdateTime(java.time.LocalDateTime.now());
        
        lawyerCasesMapper.update(lawyerCases);
        
        caseImagesMapper.deleteByLawyerCasesId(lawyerCasesDto.getId());
        
        if (lawyerCasesDto.getImages() != null && !lawyerCasesDto.getImages().isEmpty()) {
            for (CaseImages image : lawyerCasesDto.getImages()) {
                image.setBizType("case");
                image.setLawyerCasesId(lawyerCasesDto.getId());
                image.setLegalHelpId(null);
                image.setCreateTime(java.time.LocalDateTime.now());
                caseImagesMapper.insert(image);
            }
        }
    }

    @Override
    @Transactional
    public LawyerCasesDto getLawyerCaseById(Long id) {
        LawyerCases lawyerCase = lawyerCasesMapper.selectById(id);
        
        if (lawyerCase == null) {
            return null;
        }
        
        LawyerCasesDto dto = new LawyerCasesDto();
        dto.setId(lawyerCase.getId());
        dto.setLawyerId(lawyerCase.getLawyerId());
        dto.setSysUserInfoId(lawyerCase.getSysUserInfoId());
        dto.setCaseType(lawyerCase.getCaseType());
        dto.setTitle(lawyerCase.getTitle());
        dto.setDescription(lawyerCase.getDescription());
        dto.setResult(lawyerCase.getResult());
        dto.setCreateTime(lawyerCase.getCreateTime());
        dto.setUpdateTime(lawyerCase.getUpdateTime());
        
        List<CaseImages> images = caseImagesMapper.selectByLawyerCasesId(id);
        dto.setImages(images);
        
        return dto;
    }

    @Override
    @Transactional
    public void deleteLawyerCase(Long id) {
        caseImagesMapper.deleteByLawyerCasesId(id);
        
        lawyerCasesMapper.deleteById(id);
    }
}
