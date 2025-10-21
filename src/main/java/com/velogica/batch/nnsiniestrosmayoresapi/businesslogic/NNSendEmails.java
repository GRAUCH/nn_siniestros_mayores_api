package com.velogica.batch.nnsiniestrosmayoresapi.businesslogic;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.StringTokenizer;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import lombok.extern.slf4j.Slf4j;


/** The Constant log. */
@Slf4j
/**
 * Class for processing send the mails
 */
public class NNSendEmails {

    /** The port. */
    private String port;
    
    /** The host. */
    private String host;
    
    /** The from. */
    private String from;
    
    /** The user. */
    private String user;
    
    /** The password. */
    private String password;
    
    /** The destinatarios. */
    private List<String> destinatarios = new ArrayList<>();
    
    /** The copia. */
    private List<String> copia = new ArrayList<>();

    /**
     * Instantiates a new NN send emails.
     *
     * @param port the port
     * @param host the host
     * @param from the from
     * @param to the to
     * @param cc the cc
     * @param user the user
     * @param password the password
     */
    public NNSendEmails(String port, String host, String from, String to, String cc, String user, String password) {
        this.port = port;
        this.host = host;
        this.from = from;
        this.user = user;
        this.password = password;
        StringTokenizer st = new StringTokenizer(to, ",");
        while (st.hasMoreElements()) {
            destinatarios.add(st.nextElement().toString());
        }

        if (cc != null) {
            st = new StringTokenizer(cc, ",");
            while (st.hasMoreElements()) {
                copia.add(st.nextElement().toString());
            }
        }
    }

    /**
     * Enviar mail.
     *
     * @param asunto the asunto
     * @param mensaje the mensaje
     */
    public void enviarMail(String asunto, String mensaje) {

        Properties props = new Properties();

        props.put("mail.debug", "false");
        props.put("mail.smtp.auth", true);
        props.put("mail.smtp.port", port);
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.socketFactory.fallback", "false");

        Session session = Session.getInstance(props);

        try {

            Message msg = new MimeMessage(session);

            InternetAddress addressFrom = new InternetAddress(from);

            msg.setFrom(addressFrom);

            Transport t = session.getTransport("smtp");

            t.connect(user, password);

            for (int i = 0; i < destinatarios.size(); i++) {
                msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatarios.get(i), false));

                if (copia != null && copia.size() > 0) {
                    for (int j = 0; j < copia.size(); j++) {
                        msg.setRecipients(Message.RecipientType.CC, InternetAddress.parse(copia.get(j), false));
                    }
                }

                msg.setSubject(asunto);
                msg.setContent(mensaje, "text/plain; charset=UTF-8");
                t.sendMessage(msg, msg.getAllRecipients());
            }

            t.close();

        } catch (MessagingException e) {
            log.error(e.getMessage());
        }
    }

    public String formatMensaje(String mensaje, String peticion, String respuesta) {
        StringBuilder sb = new StringBuilder("Mensaje:\n");

        sb.append(mensaje).append("\nDetalles:\n\tPetici\u00f3n:\n").append(peticion).append("\n\tRespuesta:\n").append(respuesta);

        return sb.toString();
    }
    
    public String formatMensaje(String mensaje, String trace) {
    	StringBuilder sb = new StringBuilder("Mensaje:\n");
    	
    	sb.append(mensaje).append("\nTraza:\n\t").append(trace);
    	
    	return sb.toString();
    }
}
