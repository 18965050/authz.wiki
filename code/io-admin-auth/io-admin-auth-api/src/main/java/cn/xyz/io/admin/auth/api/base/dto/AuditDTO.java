package cn.xyz.io.admin.auth.api.base.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * creator modifier auditor
 */
public class AuditDTO implements Serializable {

    private static final long serialVersionUID = -3608368223777368121L;
    private Long createId;
    private Long modifyId;
    private Date createTime;
    private Date modifyTime;

    // 兼容老表, 老表中有ADDER_NAME, UPDATER_NAME字段
    private String createName;
    private String modifyName;

    /**
     * @return the createId
     */
    public Long getCreateId() {
        return createId;
    }

    /**
     * @param createId the createId to set
     */
    public void setCreateId(Long createId) {
        this.createId = createId;
    }

    /**
     * @return the modifyId
     */
    public Long getModifyId() {
        return modifyId;
    }

    /**
     * @param modifyId the modifyId to set
     */
    public void setModifyId(Long modifyId) {
        this.modifyId = modifyId;
    }

    /**
     * @return the createTime
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * @param createTime the createTime to set
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * @return the modifyTime
     */
    public Date getModifyTime() {
        return modifyTime;
    }

    /**
     * @param modifyTime the modifyTime to set
     */
    public void setModifyTime(Date modifyTime) {
        this.modifyTime = modifyTime;
    }

    public String getCreateName() {
        return createName;
    }

    public void setCreateName(String createName) {
        this.createName = createName;
    }

    public String getModifyName() {
        return modifyName;
    }

    public void setModifyName(String modifyName) {
        this.modifyName = modifyName;
    }

}
