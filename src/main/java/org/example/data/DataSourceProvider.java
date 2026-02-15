package org.example.data;

import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;

public class DataSourceProvider {
        private static final String URL = "jdbc:mysql://localhost:3306/games";
        private static final String USER = System.getenv("DB_USER");
        private static final String PASSWORD = System.getenv("DB_PASSWORD");

        private DataSourceProvider() {
        }
        public static DataSource create(){
            if (USER == null || PASSWORD == null) {
                throw new IllegalStateException("Faltan variables de entorno DB_USER y DB_PASSWORD");
            }
            MysqlDataSource ds = new MysqlDataSource();
            ds.setURL(URL);
            ds.setUser(USER);
            ds.setPassword(PASSWORD);
            return ds;
        }
}
