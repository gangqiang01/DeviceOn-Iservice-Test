package com.advantech.mdm.dbmger.entity;

import javax.persistence.*;

/**
 * @date ：Created in 8/7/19 11:53 AM
 * @description：kiosk
 */
@Entity
@Table(name = "aimworkorder_item", schema = "public")
public class WorkorderItem {
    @Id
    @SequenceGenerator(name = "workorder_item_wiid_seq", allocationSize = 1, initialValue = 1, sequenceName = "workorder_item_wiid_seq")
    @GeneratedValue(generator = "workorder_item_wiid_seq", strategy = GenerationType.SEQUENCE)
    @Column(unique = true, nullable = false)
    private long wiid;

    @Column(nullable = false)
    private String filename;

    @Column(length = 1024*5)
    private String pkgname;

    private String versionname;

    private String versioncode;

    @Column(nullable = false)
    private String target;

    @Column(nullable = false)
    private String address;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wid")
    private Workorder workorder;

    public WorkorderItem(){}

    public WorkorderItem(String filename){
        this.filename = filename;
    }

    public long getwiid(){
        return this.wiid;
    }
    private void setwiid(long wiid){
        this.wiid = wiid;
    }

    public String getFilename(){
        return this.filename;
    }
    public void setFilename(String filename){
        this.filename = filename;
    }

    public String getPkgname(){
        return this.pkgname;
    }
    public void setPkgname(String pkgname){
        this.pkgname = pkgname;
    }


    public String getVersionname(){
        return this.versionname;
    }
    public void setVersionname(String versionname){
        this.versionname = versionname;
    }

    public String getVersioncode(){
        return this.versioncode;
    }
    public void setVersioncode(String versioncode){
        this.versioncode = versioncode;
    }

    public String getTarget(){
        return this.target;
    }
    public void setTarget(String target){
        this.target = target;
    }

    public Workorder getWorkorder(){
        return this.workorder;
    }
    public void setWorkorder(Workorder workorder){
        this.workorder = workorder;
    }

    public String getAddress(){
        return this.address;
    }
    public void setAddress(String address){
        this.address = address;
    }
    
}
