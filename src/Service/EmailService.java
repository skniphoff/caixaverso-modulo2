package Service;

public class EmailService {

    //Fiz dessa forma para ficar melhor na apresentação do menu - esperando a thread finalizar para seguir

    public void enviarEmail(String destinatario, String assunto, String corpo) {
        Thread thread = new Thread(() -> {
            System.out.printf("📨 Enviando e-mail para %s...%n", destinatario);
            try {
                Thread.sleep(2000); // simula tempo de envio
            } catch (InterruptedException e) {
                System.out.println("⚠️ Falha no envio de e-mail.");
            }
            System.out.printf("✅ E-mail enviado para %s: %s%n", destinatario, assunto);
            System.out.println(corpo);
        });

        thread.start();

        try {
            thread.join(); // espera a thread terminar antes de continuar
        } catch (InterruptedException e) {
            System.out.println("⚠️ Erro ao aguardar envio de e-mail.");
        }
    }
}

