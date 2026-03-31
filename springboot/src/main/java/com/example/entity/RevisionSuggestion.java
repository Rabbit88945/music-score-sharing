package com.example.entity;

import java.util.Date;

/**
 * 修订建议实体类
 */
public class RevisionSuggestion {

    /**主键 ID */
    private Integer id;
    
    /**乐谱 ID */
    private Integer goodsId;
    
    /**乐谱名称 */
    private String goodsName;
    
    /**提交人 ID */
    private Integer userId;
    
    /**提交人姓名 */
    private String userName;
    
    /**提交人头像 */
    private String userAvatar;
    
    /**修订内容 */
    private String content;
    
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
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
}
