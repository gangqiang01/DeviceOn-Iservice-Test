package com.advantech.mdm.dbmger.entity;

import javax.persistence.*;

/**
 * @date ：Created in 12/3/19 1:27 PM
 * @description：solution apps db
 */
@Entity
@Table(name = "aimsolutionapp", schema = "public")
public class SolutionApp implements java.io.Serializable{
    private long said;
    private String name;
    private String description;
    //appname is solution app pkgname
    private String appname;
    private String iconAddress;
    private String url;
    private User user;

    public SolutionApp() {

    }
    private SolutionApp(long said) {
        this.said = said;
    }

    public SolutionApp(String name) {
        this.name = name;
    }


    @Id
    @SequenceGenerator(name = "devicegroup_said_seq", allocationSize = 1, initialValue = 1, sequenceName = "devicegroup_said_seq")
    @GeneratedValue(generator = "devicegroup_said_seq", strategy = GenerationType.SEQUENCE)
    @Column(name = "said", unique = true, nullable = false)
    public long getSaid() {
        return this.said;
    }

    private void setSaid(long said) {
        this.said = said;
    }


    @Column(name = "name", unique = true, length = 256)
    public String getName() {
        return this.name;
    }
    public void setName(String name) {
        this.name = name;
    }

    @Column(name = "description")
    public String getDescription(){
        return this.description;
    }
    public void setDescription(String description){
        this.description = description;
    }

    @Column(name = "appname", unique = true, length = 256)
    public String getAppname(){
        return this.appname;
    }
    public void setAppname(String appname){
        this.appname = appname;
    }

    public String getIconAddress(){
        return this.iconAddress;
    }
    public void setIconAddress(String iconAddress){
        this.iconAddress = iconAddress;
    }

    public String getUrl(){
        return this.url;
    }
    public void setUrl(String url){
        this.url = url;
    }


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uid")
    public User getUser() {
        return this.user;
    }
    public void setUser(User user) {
        this.user = user;
    }
}
