package com.example.entity;

import java.time.LocalDateTime;

/**
 * 公告实体类
 */
public class Notice {

    /**主键 ID */
    private Integer id;
    /**公告标题 */
    private String title;
    /**公告内容 */
    private String content;
    /**发布管理员 ID */
    private Integer adminId;
    /**发布管理员姓名 */
    private String adminName;
    /**发布时间 */
    private LocalDateTime createTime;
    /**更新时间 */
    private LocalDateTime updateTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getAdminId() {
        return adminId;
    }

    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
