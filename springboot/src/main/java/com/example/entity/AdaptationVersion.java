package com.example.entity;

import java.util.Date;

/**
 * 改编版本实体类
 */
public class AdaptationVersion {

    /**主键 ID */
    private Integer id;
    
    /**关联乐谱 ID */
    private Integer goodsId;
    
    /**乐谱名称 */
    private String goodsName;
    
    /**父版本 ID（用于形成链式结构） */
    private Integer parentId;
    
    /**版本名称 */
    private String versionName;
    
    /**创作者 ID */
    private Integer userId;
    
    /**创作者姓名 */
    private String userName;
    
    /**创作者头像 */
    private String userAvatar;
    
    /**版本描述 */
    private String description;
    
    /**改编内容 */
    private String content;
    
    /**文档链接 */
    private String document;
    
    /**版本封面图 */
    private String img;
    
    /**状态：待审核、已通过、已拒绝 */
    private String status;
    
    /**管理员审核意见 */
    private String adminComment;
    
    /**创建时间 */
    private Date createTime;
    
    /**审核时间 */
    private Date reviewTime;
    
    /**审核人 ID */
    private Integer reviewerId;
    
    /**审核人姓名 */
    private String reviewerName;
    
    /**版本层级（用于递归查询优化） */
    private Integer level;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(Integer goodsId) {
        this.goodsId = goodsId;
    }

    public String getGoodsName() {
        return goodsName;
    }

    public void setGoodsName(String goodsName) {
        this.goodsName = goodsName;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public String getVersionName() {
        return versionName;
    }

    public void setVersionName(String versionName) {
        this.versionName = versionName;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserAvatar() {
        return userAvatar;
    }

    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDocument() {
        return document;
    }

    public void setDocument(String document) {
        this.document = document;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAdminComment() {
        return adminComment;
    }

    public void setAdminComment(String adminComment) {
        this.adminComment = adminComment;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(Date reviewTime) {
        this.reviewTime = reviewTime;
    }

    public Integer getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Integer reviewerId) {
        this.reviewerId = reviewerId;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }
}
