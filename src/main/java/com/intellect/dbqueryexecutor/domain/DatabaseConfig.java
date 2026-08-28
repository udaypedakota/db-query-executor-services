package com.intellect.dbqueryexecutor.domain;

public class DatabaseConfig {
	
    private String name;
    private String url;
    private String username;
    private String password;
    private String driverClassName;
    private int maximumPoolSize = 10;
    private int minimumIdle = 2;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getUrl() {
		return url;
	}
	public void setUrl(String url) {
		this.url = url;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getDriverClassName() {
		return driverClassName;
	}
	public void setDriverClassName(String driverClassName) {
		this.driverClassName = driverClassName;
	}
	public int getMaximumPoolSize() {
		return maximumPoolSize;
	}
	public void setMaximumPoolSize(int maximumPoolSize) {
		this.maximumPoolSize = maximumPoolSize;
	}
	public int getMinimumIdle() {
		return minimumIdle;
	}
	public void setMinimumIdle(int minimumIdle) {
		this.minimumIdle = minimumIdle;
	}
	@Override
	public String toString() {
		return "DatabaseConfig [name=" + name + ", url=" + url + ", username=" + username + ", password=" + password
				+ ", driverClassName=" + driverClassName + ", maximumPoolSize=" + maximumPoolSize + ", minimumIdle="
				+ minimumIdle + "]";
	}
    
}
