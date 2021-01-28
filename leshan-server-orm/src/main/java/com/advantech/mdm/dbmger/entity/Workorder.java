package com.advantech.mdm.dbmger.entity;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "aimworkorder", schema = "public")
public class Workorder implements java.io.Serializable {
    @Id
    @SequenceGenerator(name = "workorder_wid_seq", allocationSize = 1, initialValue = 1, sequenceName = "workorder_wid_seq")
    @GeneratedValue(generator = "workorder_wid_seq", strategy = GenerationType.SEQUENCE)
    @Column(name = "wid", unique = true, nullable = false)
    private long wid;

    @Column(name = "name", unique = true, length = 256)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "type")
    private String type;

    private Long ts;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uid")
    private User user;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "workorder", cascade={CascadeType.REMOVE})
    private Set<WorkorderItem> workorderItems = new HashSet<WorkorderItem>(0);

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "workorder",  cascade={CascadeType.REMOVE})
    private Set<WorkorderStatus> workorderStatuses = new HashSet<WorkorderStatus>(0);

    public Workorder() {
    }

    private Workorder(long wid) {
        this.wid = wid;
    }

    public Workorder(String name) {
        this.name = name;
    }
    public Workorder(Long wid, String name) {
        this.wid = wid;
        this.name = name;
    }


    public long getWid() {
        return this.wid;
    }

    private void setWid(long wid) {
        this.wid = wid;
    }



    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getDescription(){
        return this.description;
    }
    public void setDescription(String description){
        this.description = description;
    }


    public User getUser() {
        return this.user;
    }
    public void setUser(User user) {
        this.user = user;
    }

    public long getTs(){
        return this.ts;
    }
    public void setTs(long ts){
        this.ts = ts;
    }

    public String getType(){
        return this.type;
    }
    public void setType(String type){
        this.type = type;
    }

    public Set<WorkorderItem> getWorkorderItems() {
        return this.workorderItems;
    }
    public void setWorkorderItems(Set<WorkorderItem> workorderItems) {
        this.workorderItems = workorderItems;
    }

    public Set<WorkorderStatus> getWorkorderStatuses() {
        return this.workorderStatuses;
    }
    public void setWorkorderStatuses(Set<WorkorderStatus> workorderStatuses) {
        this.workorderStatuses = workorderStatuses;
    }

}
