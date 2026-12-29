import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

public class HospitalWebApp {
    private static final String URL = "jdbc:mysql://localhost:3306/hospital";
    private static final String USER = "root";
    private static final String PASS = "1234";

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", HospitalWebApp::handleHome);
        server.createContext("/addPatient", HospitalWebApp::handleAddPatient);
        server.createContext("/bookAppointment", HospitalWebApp::handleBookAppointment);
        server.createContext("/deletePatient", HospitalWebApp::handleDeletePatient);
        server.setExecutor(null);
        server.start();
        System.out.println("Pro Hospital Website Started: http://localhost:8080");
    }

    private static void handleHome(HttpExchange exchange) throws IOException {
        int patientCount = 0, doctorCount = 0, appCount = 0;
        StringBuilder patientOptions = new StringBuilder();
        StringBuilder doctorOptions = new StringBuilder();
        StringBuilder patientRows = new StringBuilder();
        StringBuilder doctorRows = new StringBuilder();
        StringBuilder appRows = new StringBuilder();

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            ResultSet rsP = conn.createStatement().executeQuery("SELECT * FROM patients ORDER BY id DESC");
            while (rsP.next()) {
                patientCount++;
                int id = rsP.getInt("id");
                String name = rsP.getString("name");
                patientOptions.append("<option value='").append(id).append("'>#").append(id).append(" - ").append(name).append("</option>");
                patientRows.append("<tr><td>#").append(id).append("</td><td><b>").append(name).append("</b></td><td>")
                        .append(rsP.getInt("age")).append(" yrs</td><td><span class='badge'>").append(rsP.getString("gender")).append("</span></td>")
                        .append("<td><a href='/deletePatient?id=").append(id).append("' class='del-btn'>Delete</a></td></tr>");
            }

            ResultSet rsD = conn.createStatement().executeQuery("SELECT * FROM doctors");
            while (rsD.next()) {
                doctorCount++;
                int id = rsD.getInt("id");
                String name = rsD.getString("name");
                String spec = rsD.getString("specialization");
                doctorOptions.append("<option value='").append(id).append("'>").append(name).append(" (").append(spec).append(")</option>");
                doctorRows.append("<tr><td>#").append(id).append("</td><td><b>").append(name).append("</b></td><td><span class='spec-badge'>")
                        .append(spec).append("</span></td><td><span class='dot'></span> Available</td></tr>");
            }

            String q = "SELECT a.id, p.name AS pn, d.name AS dn, d.specialization, a.appointment_date FROM appointments a JOIN patients p ON a.patient_id = p.id JOIN doctors d ON a.doctor_id = d.id ORDER BY a.appointment_date DESC";
            ResultSet rsA = conn.createStatement().executeQuery(q);
            while (rsA.next()) {
                appCount++;
                appRows.append("<tr><td>#").append(rsA.getInt("id")).append("</td><td><b>").append(rsA.getString("pn")).append("</b></td><td>")
                        .append(rsA.getString("dn")).append(" (").append(rsA.getString("specialization")).append(")</td><td>")
                        .append(rsA.getString("appointment_date")).append("</td><td><span class='ok'>Confirmed</span></td></tr>");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        StringBuilder h = new StringBuilder();
        h.append("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Sahyadri Hospital Portal</title><style>");
        h.append("*{box-sizing:border-box;margin:0;padding:0;font-family:'Segoe UI',sans-serif;} body{display:flex;background:#f4f7fe;color:#1e293b;}");
        h.append(".side{width:240px;background:#0f172a;color:#fff;padding:25px 18px;position:fixed;height:100vh;}");
        h.append(".logo{font-size:20px;font-weight:700;color:#38bdf8;margin-bottom:30px;border-bottom:1px solid #1e293b;padding-bottom:15px;}");
        h.append(".nav a{display:block;color:#94a3b8;text-decoration:none;padding:11px 14px;border-radius:8px;margin-bottom:6px;font-weight:500;}");
        h.append(".nav a:hover,.nav a.act{background:#1e293b;color:#38bdf8;}");
        h.append(".sos{margin-top:40px;background:#dc2626;padding:14px;border-radius:10px;text-align:center;font-size:13px;}");
        h.append(".main{margin-left:240px;flex:1;padding:24px 32px;}");
        h.append(".top{display:flex;justify-content:space-between;align-items:center;background:#fff;padding:16px 24px;border-radius:12px;margin-bottom:22px;box-shadow:0 2px 8px rgba(0,0,0,0.04);}");
        h.append(".live{background:#dcfce7;color:#15803d;padding:6px 14px;border-radius:20px;font-size:13px;font-weight:600;}");
        h.append(".stats{display:grid;grid-template-columns:repeat(3,1fr);gap:18px;margin-bottom:22px;}");
        h.append(".sc{background:#fff;padding:20px;border-radius:12px;border-left:5px solid #0284c7;box-shadow:0 2px 8px rgba(0,0,0,0.04);}");
        h.append(".sc.g{border-left-color:#10b981;} .sc.p{border-left-color:#8b5cf6;} .sc h2{font-size:30px;margin-top:5px;}");
        h.append(".grid{display:grid;grid-template-columns:1fr 1fr;gap:20px;margin-bottom:22px;}");
        h.append(".card{background:#fff;padding:22px;border-radius:12px;box-shadow:0 2px 8px rgba(0,0,0,0.04);margin-bottom:20px;}");
        h.append("h3{margin-bottom:15px;border-bottom:1px solid #f1f5f9;padding-bottom:10px;color:#0f172a;}");
        h.append("label{display:block;font-size:13px;font-weight:600;color:#475569;margin-bottom:5px;}");
        h.append("input,select{width:100%;padding:10px;margin-bottom:14px;border:1px solid #cbd5e1;border-radius:8px;background:#f8fafc;}");
        h.append("button{width:100%;padding:12px;background:#0284c7;color:#fff;border:none;border-radius:8px;font-weight:600;cursor:pointer;}");
        h.append("button.bg{background:#10b981;} table{width:100%;border-collapse:collapse;}");
        h.append("th{text-align:left;padding:11px;background:#f8fafc;color:#64748b;font-size:13px;border-bottom:2px solid #e2e8f0;}");
        h.append("td{padding:12px 11px;border-bottom:1px solid #f1f5f9;font-size:14px;}");
        h.append(".badge{background:#e0f2fe;color:#0369a1;padding:3px 9px;border-radius:6px;font-size:12px;font-weight:600;}");
        h.append(".spec-badge{background:#f3e8ff;color:#7e22ce;padding:3px 9px;border-radius:6px;font-size:12px;font-weight:600;}");
        h.append(".ok{background:#dcfce7;color:#15803d;padding:3px 9px;border-radius:6px;font-size:12px;font-weight:600;}");
        h.append(".dot{height:8px;width:8px;background:#10b981;border-radius:50%;display:inline-block;}");
        h.append(".del-btn{color:#ef4444;text-decoration:none;font-size:12px;font-weight:600;padding:4px 8px;border:1px solid #fecaca;border-radius:5px;}");
        h.append("</style></head><body>");

        h.append("<div class='side'><div class='logo'>🏥 Sahyadri Care</div><div class='nav'>");
        h.append("<a href='#top' class='act'>📊 Dashboard</a><a href='#forms'>➕ Add Patient</a><a href='#forms'>📅 Book Appointment</a>");
        h.append("<a href='#patients'>🧑‍🤝‍🧑 Patients List</a><a href='#doctors'>👨‍⚕️ Doctors List</a></div>");
        h.append("<div class='sos'>🚑 24/7 Emergency<br><b>+91 20 6721 5000</b></div></div>");

        h.append("<div class='main' id='top'><div class='top'><div><h1>Hospital Management Portal</h1><small>Pune • Live MySQL Connected</small></div><span class='live'>● System Online</span></div>");
        h.append("<div class='stats'><div class='sc'><p>Total Patients</p><h2>").append(patientCount).append("</h2></div>");
        h.append("<div class='sc g'><p>Specialist Doctors</p><h2>").append(doctorCount).append("</h2></div>");
        h.append("<div class='sc p'><p>Appointments</p><h2>").append(appCount).append("</h2></div></div>");

        h.append("<div class='grid' id='forms'><div class='card'><h3>➕ Patient Registration</h3><form method='POST' action='/addPatient'>");
        h.append("<label>Full Name</label><input type='text' name='name' required>");
        h.append("<label>Age</label><input type='number' name='age' required>");
        h.append("<label>Gender</label><select name='gender'><option>Male</option><option>Female</option><option>Other</option></select>");
        h.append("<button type='submit'>Register Patient</button></form></div>");

        h.append("<div class='card'><h3>📅 Book Appointment</h3><form method='POST' action='/bookAppointment'>");
        h.append("<label>Select Patient</label><select name='patient_id'>").append(patientOptions).append("</select>");
        h.append("<label>Select Doctor</label><select name='doctor_id'>").append(doctorOptions).append("</select>");
        h.append("<label>Date</label><input type='date' name='date' required>");
        h.append("<button type='submit' class='bg'>Confirm Appointment</button></form></div></div>");

        h.append("<div class='card'><h3>📋 Scheduled Appointments</h3><table><tr><th>ID</th><th>Patient</th><th>Doctor</th><th>Date</th><th>Status</th></tr>");
        h.append(appRows.length() > 0 ? appRows : "<tr><td colspan='5'>No appointments booked yet.</td></tr>").append("</table></div>");

        h.append("<div class='grid'><div class='card' id='patients'><h3>🧑‍🤝‍🧑 Patient Directory</h3><table><tr><th>ID</th><th>Name</th><th>Age</th><th>Gender</th><th>Action</th></tr>");
        h.append(patientRows).append("</table></div>");

        h.append("<div class='card' id='doctors'><h3>👨‍⚕️ Available Doctors</h3><table><tr><th>ID</th><th>Doctor</th><th>Department</th><th>Status</th></tr>");
        h.append(doctorRows).append("</table></div></div></div></body></html>");

        byte[] res = h.toString().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, res.length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(res); }
    }

    private static void handleAddPatient(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> p = parse(ex);
            try (Connection c = DriverManager.getConnection(URL, USER, PASS);
                 PreparedStatement ps = c.prepareStatement("INSERT INTO patients(name, age, gender) VALUES(?,?,?)")) {
                ps.setString(1, p.get("name"));
                ps.setInt(2, Integer.parseInt(p.get("age")));
                ps.setString(3, p.get("gender"));
                ps.executeUpdate();
            } catch (Exception e) { e.printStackTrace(); }
        }
        redirect(ex);
    }

    private static void handleBookAppointment(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> p = parse(ex);
            try (Connection c = DriverManager.getConnection(URL, USER, PASS);
                 PreparedStatement ps = c.prepareStatement("INSERT INTO appointments(patient_id, doctor_id, appointment_date) VALUES(?,?,?)")) {
                ps.setInt(1, Integer.parseInt(p.get("patient_id")));
                ps.setInt(2, Integer.parseInt(p.get("doctor_id")));
                ps.setString(3, p.get("date"));
                ps.executeUpdate();
            } catch (Exception e) { e.printStackTrace(); }
        }
        redirect(ex);
    }

    private static void handleDeletePatient(HttpExchange ex) throws IOException {
        String q = ex.getRequestURI().getQuery();
        if (q != null && q.startsWith("id=")) {
            int id = Integer.parseInt(q.split("=")[1]);
            try (Connection c = DriverManager.getConnection(URL, USER, PASS)) {
                PreparedStatement p1 = c.prepareStatement("DELETE FROM appointments WHERE patient_id=?");
                p1.setInt(1, id); p1.executeUpdate();
                PreparedStatement p2 = c.prepareStatement("DELETE FROM patients WHERE id=?");
                p2.setInt(1, id); p2.executeUpdate();
            } catch (Exception e) { e.printStackTrace(); }
        }
        redirect(ex);
    }

    private static Map<String, String> parse(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=");
            if (kv.length == 2) map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8), URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
        }
        return map;
    }

    private static void redirect(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().set("Location", "/");
        ex.sendResponseHeaders(302, -1);
    }
}

