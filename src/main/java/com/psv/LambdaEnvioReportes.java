package com.psv;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.google.gson.Gson;
import com.psv.dto.ReporteDto;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.Body;
import software.amazon.awssdk.services.ses.model.Content;
import software.amazon.awssdk.services.ses.model.Message;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;

import java.text.NumberFormat;
import java.util.Locale;

public class LambdaEnvioReportes implements RequestHandler<SQSEvent, String> {

    private final SesClient sesClient;
    private final String senderEmail;
    private final Gson gson;

    public LambdaEnvioReportes() {
        this.sesClient = SesClient.create();
        this.senderEmail = System.getenv("SENDER_EMAIL");
        this.gson = new Gson();
    }

    @Override
    public String handleRequest(SQSEvent sqsEvent, Context context) {

        for (SQSEvent.SQSMessage message : sqsEvent.getRecords()) {

            context.getLogger().log("Iniciando proceso de envío de reportes...");

            context.getLogger().log(message.getBody() + " " + "Body");

            String body = message.getBody();
            context.getLogger().log("Body recibido" + body);

            ReporteDto reporteDto = gson.fromJson(body, ReporteDto.class);

            context.getLogger().log("tamaño de admins " + reporteDto.getUsers().size());

            context.getLogger().log("Usuario a notificar: " + reporteDto.getUsers());

            NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

            String valorTotalPrestamos = formatoMoneda.format(reporteDto.getValorTotalPrestamos());

            reporteDto.getUsers().forEach(userDto -> {
                String mensajeHTML = crearMensajeHTMLCorte(userDto.getFirstName() + "  " + userDto.getLastName(), reporteDto.getTotalPrestamos(), valorTotalPrestamos);
                SendEmailRequest emailRequest = getSendEmailRequest(senderEmail, userDto.getEmail(), "Corte de Créditos Activos", mensajeHTML);

                try {
                    sesClient.sendEmail(emailRequest);
                } catch (Exception e) {
                    context.getLogger().log("Error procesando mensaje: " + e.getMessage());
                }
            });


        }

        return "";
    }


    private SendEmailRequest getSendEmailRequest(String senderEmail, String recipientEmail, String subject, String htmlBody) {

        return SendEmailRequest.builder()
                .source(senderEmail)
                .destination(d -> d.toAddresses(recipientEmail))
                .message(Message.builder()
                        .subject(Content.builder().data(subject).build())
                        .body(Body.builder()
                                .html(Content.builder().data(htmlBody).build())
                                .build())
                        .build())
                .build();


    }

    private String crearMensajeHTMLCorte(String nombre, int numeroCreditos, String totalPrestamos) {
        return "<!DOCTYPE html>" +
                "<html lang='es'>" +
                "<head>" +
                "    <meta charset='UTF-8'>" +
                "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "    <title>Informe de Corte de Créditos Activos</title>" +
                "    <style>" +
                "        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; margin: 0; padding: 0; }" +
                "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "        .header { background-color: #f8f9fa; padding: 20px; text-align: center; }" +
                "        .content { background-color: #ffffff; padding: 30px; border-radius: 5px; border: 1px solid #e9ecef; }" +
                "        .highlight { font-size: 24px; font-weight: bold; color: #007bff; }" +
                "        .details { background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0; }" +
                "        .detail-row { display: flex; justify-content: space-between; margin-bottom: 10px; }" +
                "        .detail-label { font-weight: bold; }" +
                "        .footer { margin-top: 20px; text-align: center; font-size: 12px; color: #6c757d; }" +
                "    </style>" +
                "</head>" +
                "<body>" +
                "    <div class='container'>" +
                "        <div class='header'>" +
                "            <h1>Informe de Corte de Créditos Activos</h1>" +
                "        </div>" +
                "        <div class='content'>" +
                "            <p>Hola <strong>" + nombre + "</strong>,</p>" +
                "            <p>Te enviamos un resumen con el estado de tus créditos activos:</p>" +
                "            <div class='details'>" +
                "                <div class='detail-row'>" +
                "                    <span class='detail-label'>Número de créditos activos:</span>" +
                "                    <span class='highlight'>" + numeroCreditos + "</span>" +
                "                </div>" +
                "                <div class='detail-row'>" +
                "                    <span class='detail-label'>Total de préstamos:</span>" +
                "                    <span class='highlight'>" + totalPrestamos + "</span>" +
                "                </div>" +
                "            </div>" +
                "            <p>Si tienes alguna duda o pregunta, no dudes en contactarnos.</p>" +
                "        </div>" +
                "        <div class='footer'>" +
                "            <p>Este es un mensaje automático, por favor no respondas a este correo.</p>" +
                "            <p>&copy; 2024 Banco Colombia. Todos los derechos reservados.</p>" +
                "        </div>" +
                "    </div>" +
                "</body>" +
                "</html>";
    }


}
