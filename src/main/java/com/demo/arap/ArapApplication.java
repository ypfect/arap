package com.demo.arap;

import com.sun.net.httpserver.HttpServer;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * arap 业务服务（mock）。
 * 启动时连接 PostgreSQL（部署阶段已由升级 SQL 准备好库结构与数据），
 * 提供 HTTP 接口返回应收单列表与库版本，对标公司 apps/arap 的运行形态。
 */
public class ArapApplication {

  static String host = env("PGHOST", "host.docker.internal");
  static String port = env("PGPORT", "5432");
  static String db = env("PGDB", "arap_target");
  static String user = env("PGUSER", "postgres");
  static String pass = env("PGPASS", "123");

  public static void main(String[] args) throws Exception {
    Class.forName("org.postgresql.Driver");
    String url = "jdbc:postgresql://" + host + ":" + port + "/" + db;
    System.out.println("==> arap 连接数据库: " + url);

    int httpPort = 8801;
    HttpServer server = HttpServer.create(new InetSocketAddress(httpPort), 0);

    server.createContext("/", exchange -> {
      String body;
      try {
        body = query(url);
      } catch (Exception e) {
        body = "ERROR: " + e.getMessage();
      }
      byte[] b = body.getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
      exchange.sendResponseHeaders(200, b.length);
      try (OutputStream os = exchange.getResponseBody()) {
        os.write(b);
      }
    });

    server.start();
    System.out.println("==> arap HTTP 服务监听 :" + httpPort);
  }

  static String query(String url) throws Exception {
    StringBuilder sb = new StringBuilder();
    try (Connection c = DriverManager.getConnection(url, user, pass);
         Statement st = c.createStatement()) {
      try (ResultSet rs = st.executeQuery("SELECT version FROM meta_buildtime ORDER BY id DESC LIMIT 1")) {
        if (rs.next()) {
          sb.append("arap service running, db version: ").append(rs.getString("version")).append("\n");
        }
      }
      sb.append("应收单列表:\n");
      try (ResultSet rs = st.executeQuery("SELECT bill_no, customer, amount FROM ar_bill ORDER BY id")) {
        while (rs.next()) {
          sb.append("  - ").append(rs.getString("bill_no"))
            .append(" | ").append(rs.getString("customer"))
            .append(" | ").append(rs.getString("amount")).append("\n");
        }
      }
    }
    return sb.toString();
  }

  static String env(String k, String def) {
    String v = System.getenv(k);
    return (v == null || v.isEmpty()) ? def : v;
  }
}
