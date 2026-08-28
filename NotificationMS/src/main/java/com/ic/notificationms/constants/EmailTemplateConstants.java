package com.ic.notificationms.constants;

public final class EmailTemplateConstants {

    private EmailTemplateConstants() {
    }

    public static final String HEADER = """
            <div style="background-color:#2c3e50;padding:16px;text-align:center;">
              <h1 style="color:#ffffff;margin:0;font-family:Arial, sans-serif;font-size:20px;">IC - Curso SOA</h1>
            </div><br>
            """;

    public static final String FOOTER = """
            <br><div style="background-color:#ecf0f1;padding:12px;text-align:center;font-family:Arial, sans-serif;font-size:12px;color:#7f8c8d;">
              Este es un mensaje generado automaticamente por el microservicio de notificaciones. Por favor no responder.
            </div>
            """;

    public static String wrap(String body) {
        return HEADER + body + FOOTER;
    }
}
