package com.advantech.mdm.dbmger.entity;

import javax.persistence.*;

import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "aimdevicegroup", schema = "public")
public class DeviceGroup implements java.io.Serializable {

	private long gid;
	private String name;
	private String description;
	private String type;
	private User user;
	private long ts;

	private long online;
	private long total;

	@Transient
	public long getOnline() {
		return this.online;
	}

	public void setOnline(long online) {
		this.online = online;
	}
	@Transient
	public long getTotal() {
		return this.total;
	}

	public void setTotal(long total) {
		this.total = total;
	}

	private Set<ClientDevice> devices = new HashSet<ClientDevice>(0);
	public DeviceGroup() {
	}

	private DeviceGroup(long gid) {
		this.gid = gid;
	}

	public DeviceGroup(String name) {
		this.name = name;
	}
	public DeviceGroup(Long gid, String name) {
		this.gid = gid;
        this.name = name;
    }

	@Id
	@SequenceGenerator(name = "devicegroup_gid_seq", allocationSize = 1, initialValue = 1, sequenceName = "devicegroup_gid_seq")
	@GeneratedValue(generator = "devicegroup_gid_seq", strategy = GenerationType.SEQUENCE)
	@Column(name = "gid", unique = true, nullable = false)
	public long getGid() {
		return this.gid;
	}

	private void setGid(long gid) {
		this.gid = gid;
	}

	@Column(name = "ts")
	public Long getTs() {
		return this.ts;
	}

	public void setTs(Long ts) {
		this.ts = ts;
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

	@Column(name = "type", length = 256)
	public String getType() {
		return this.type;
	}
	public void setType(String type) {
		this.type = type;
	}

	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uid")
    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }
    
	@ManyToMany(fetch = FetchType.LAZY,
			cascade = {
					CascadeType.PERSIST,
					CascadeType.MERGE,
					CascadeType.REMOVE
			},
			mappedBy = "deviceGroups")
    public Set<ClientDevice> getDevices() {
        return this.devices;
    }

    public void setDevices(Set<ClientDevice> devices) {
        this.devices = devices;
    }

}
