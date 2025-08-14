import jakarta.mail.*;
import jakarta.mail.internet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Properties;

@WebServlet("/bestelling")
public class BestellingServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String drank = request.getParameter("drank");
        String extra = request.getParameter("extra");
        String naam = request.getParameter("naam");
        String klantEmail = request.getParameter("email"); // voeg dit veld toe aan je formulier

        // Toon kassaticket in browser
        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();
        out.println("🧾 Kassaticket");
        out.println("Naam: " + naam);
        out.println("Drankje: " + drank);
        out.println("Extra: " + extra);
        out.println("Bedankt voor je bestelling!");

        // E-mailinstellingen
        final String afzenderEmail = "thibo.pirotte@icloud.com";
        final String wachtwoord = "Aika-12345";

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session sessie = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(afzenderEmail, wachtwoord);
            }
        });

        try {
            Message bericht = new MimeMessage(sessie);
            bericht.setFrom(new InternetAddress(afzenderEmail));
            bericht.setRecipients(Message.RecipientType.TO, InternetAddress.parse(klantEmail));
            bericht.setSubject("Bevestiging van je bestelling");

            String inhoud = String.format("""
                Hallo %s,

                Bedankt voor je bestelling!

                🧾 Kassaticket:
                Drankje: %s
                Extra wensen: %s

                Groetjes van Thibo 🍹
                """, naam, drank, extra);

            bericht.setText(inhoud);
            Transport.send(bericht);

        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}
