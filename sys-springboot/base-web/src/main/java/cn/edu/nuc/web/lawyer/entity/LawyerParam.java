package cn.edu.nuc.web.lawyer.entity;

import lombok.Data;

@Data
public class LawyerParam {
    private Long currentPage;
    private Long pageSize;
    private String name;
}
