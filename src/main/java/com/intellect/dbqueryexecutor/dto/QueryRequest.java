package com.intellect.dbqueryexecutor.dto;

import java.util.List;

public class QueryRequest{
	  	private String database;   // name of the database configuration
	    private String sql;
	    private List<Object> params;
		public String getDatabase() {
			return database;
		}
		public void setDatabase(String database) {
			this.database = database;
		}
		public String getSql() {
			return sql;
		}
		public void setSql(String sql) {
			this.sql = sql;
		}
		public List<Object> getParams() {
			return params;
		}
		public void setParams(List<Object> params) {
			this.params = params;
		}
		@Override
		public String toString() {
			return "QueryRequest [database=" + database + ", sql=" + sql + ", params=" + params + "]";
		}
}

