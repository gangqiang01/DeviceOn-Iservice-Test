package com.advantech.mdm.dbmger.entity;

import java.util.HashSet;
import java.util.Set;
import javax.persistence.*;

@Entity
@Table(name = "aimuser", schema = "public")
public class User implements java.io.Serializable {

	private long uid;
	private String name;
	private String passwd;
	private Long ts;
	private String repoIp;
	private String vncIp;
	private String vncPort;
	private String serverIp;

//	repo and manager is separate
	private String isSep;

	private int isvpn;
	private String menu;
	private int role;
	private int isShow;
	private String productname;

	private String authcode;
	private String licenseKey;
	private String email;

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	private Set<DeviceGroup> groups = new HashSet<DeviceGroup>(0);
	private Set<SolutionApp> solutionApps = new HashSet<SolutionApp>(0);

	private Set<Workorder> workorders = new HashSet<Workorder>(0);

	public User() {
	}

	private User(long uid) {
		this.uid = uid;
	}
	
	public User(String name, String passwd) {
		this.name = name;
		this.passwd = passwd;
	}

	@Id
	@SequenceGenerator(name = "user_uid_seq", allocationSize = 1, initialValue = 1, sequenceName = "user_uid_seq")  
	@GeneratedValue(generator = "user_uid_seq", strategy = GenerationType.SEQUENCE)
	@Column(name = "uid", unique = true, nullable = false)
	public long getUid() {
		return this.uid;
	}

	private void setUid(long uid) {
		this.uid = uid;
	}

	@Column(name = "authcode", unique = true, length = 256)
	public String getAuthcode() {
		return this.authcode;
	}
	public void setAuthcode(String authcode) {
		this.authcode = authcode;
	}

	@Column(name = "licenseKey", unique = true, length = 256)
	public String getLicenseKey() {
		return this.licenseKey;
	}
	public void setLicenseKey(String licenseKey) {
		this.licenseKey = licenseKey;
	}

	@Column(name = "name", unique = true, length = 256)
	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Column(name = "passwd", length = 256)
	public String getPasswd() {
		return this.passwd;
	}

	public void setPasswd(String passwd) {
		this.passwd = passwd;
	}

	@Column(name = "ts")
	public Long getTs() {
		return this.ts;
	}

	public void setTs(Long ts) {
		this.ts = ts;
	}

	public String getRepoIp(){
		return this.repoIp;
	}
	public void setRepoIp(String repoIp){
		this.repoIp = repoIp;
	}

	public String getIsSep(){
		return this.isSep;
	}
	public void setIsSep(String isSep){
		this.isSep = isSep;
	}
	public String getServerIp(){
		return this.serverIp;
	}
	public void setServerIp(String serverIp){
		this.serverIp = serverIp;
	}

	public String getVncIp(){
		return this.vncIp;
	}

	public void setVncIp(String vncIp) {
		this.vncIp = vncIp;
	}

	public String getVncPort(){
		return this.vncPort;
	}
	public void setVncPort(String vncPort){
		this.vncPort = vncPort;
	}
	public int getIsvpn(){
		return this.isvpn;
	}
	public void setIsvpn(int isvpn){
		this.isvpn = isvpn;
	}

	@Column(name = "role")
	public int getRole(){
		return this.role;
	}
	public void setRole(int role){
		this.role = role;
	}

	public String getMenu() {
		return this.menu;
	}
	public void setMenu(String menu) {
		this.menu = menu;
	}
	//0: show, 1:not show
	public int getIsShow(){
		return this.isShow;
	}
	public void setIsShow(int isShow){
		this.isShow = isShow;
	}

	public String getProductname() {
		return this.productname;
	}
	public void setProductname(String productname) {
		this.productname = productname;
	}

	@OneToMany(fetch = FetchType.LAZY, mappedBy = "user")
    public Set<DeviceGroup> getGroups() {
        return this.groups;
    }

    public void setGroups(Set<DeviceGroup> groups) {
        this.groups = groups;
    }

	@OneToMany(fetch = FetchType.LAZY, mappedBy = "user")
	public Set<Workorder> getWorkorders() {
		return this.workorders;
	}
	public void setWorkorders(Set<Workorder> workorders) {
		this.workorders = workorders;
	}

	@OneToMany(fetch = FetchType.LAZY, mappedBy = "user")
	public Set<SolutionApp> getSolutionApps() {
		return this.solutionApps;
	}
	public void setSolutionApps(Set<SolutionApp> solutionApps) {
		this.solutionApps = solutionApps;
	}
}
