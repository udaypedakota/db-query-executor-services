package com.intellect.dbqueryexecutor.dto;

import java.util.List;
import java.util.Map;

public class QueryResponse {

	private boolean status;
	private List<Map<String, Object>> rows;
	private int num;
	private List<String> columns;
	private String message;
	
	
	public QueryResponse(boolean status, List<Map<String, Object>> rows, int num, List<String> columns,
			String message) {
		super();
		this.status = status;
		this.rows = rows;
		this.num = num;
		this.columns = columns;
		this.message = message;
	}
	public boolean isStatus() {
		return status;
	}
	public void setStatus(boolean status) {
		this.status = status;
	}
	public List<Map<String, Object>> getRows() {
		return rows;
	}
	public void setRows(List<Map<String, Object>> rows) {
		this.rows = rows;
	}
	public List<String> getColumns() {
		return columns;
	}
	public void setColumns(List<String> columns) {
		this.columns = columns;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public int getNum() {
		return num;
	}
	public void setNum(int num) {
		this.num = num;
	}
	@Override
	public String toString() {
		return "QueryResponse [status=" + status + ", rows=" + rows + ", num=" + num + ", columns=" + columns
				+ ", message=" + message + "]";
	}
	
	
}
