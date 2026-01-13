package br.com.mayker.smtp_server_test;

import br.com.mayker.smtp_server_test.config.SmtpConfig;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

@Component
public class SmtpTester {

    private static final Logger logger = LoggerFactory.getLogger(SmtpTester.class);

    @Autowired
    private SmtpConfig config;

    public void enviarEmailTeste() {
        logger.info("==========================================================");
        logger.info("Iniciando teste de envio de email via SMTP");
        logger.info("Data/Hora: {}", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        logger.info("==========================================================");

        try {
            // Log das configurações
            logConfiguracoes();

            // Criar propriedades SMTP
            Properties props = criarPropriedadesSmtp();

            // Log das propriedades JavaMail
            logPropriedadesJavaMail(props);

            // Criar sessão
            logger.info("Criando sessão SMTP...");
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    logger.debug("Autenticando com usuário: {}", config.getUsername());
                    return new PasswordAuthentication(config.getUsername(), config.getPassword());
                }
            });

            // Habilitar debug se configurado
            if (config.getDebug()) {
                logger.info("Debug do JavaMail HABILITADO - Logs detalhados do protocolo SMTP serão exibidos abaixo:");
                logger.info("----------------------------------------------------------");
                session.setDebug(true);
            }

            // Criar mensagem
            logger.info("Criando mensagem de email...");
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(config.getFrom()));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(config.getTo()));
            message.setSubject(config.getSubject());

            // Corpo do email
            String corpoEmail = criarCorpoEmail();
            message.setContent(corpoEmail, "text/html; charset=utf-8");

            logger.info("Mensagem criada com sucesso:");
            logger.info("  De: {}", config.getFrom());
            logger.info("  Para: {}", config.getTo());
            logger.info("  Assunto: {}", config.getSubject());

            // Enviar email
            logger.info("Enviando email...");
            logger.info("Conectando ao servidor SMTP: {}:{}", config.getHost(), config.getPort());

            Transport.send(message);

            logger.info("----------------------------------------------------------");
            logger.info("EMAIL ENVIADO COM SUCESSO!");
            logger.info("Verifique a caixa de entrada do destinatário: {}", config.getTo());
            logger.info("==========================================================");

        } catch (MessagingException e) {
            logger.error("==========================================================");
            logger.error("ERRO AO ENVIAR EMAIL!");
            logger.error("==========================================================");
            logger.error("Tipo da exceção: {}", e.getClass().getName());
            logger.error("Mensagem: {}", e.getMessage());

            // Log de exceções específicas
            if (e.getCause() != null) {
                logger.error("Causa raiz: {}", e.getCause().getClass().getName());
                logger.error("Mensagem da causa: {}", e.getCause().getMessage());

                // Log específico para problemas SSL/TLS
                if (e.getCause() instanceof javax.net.ssl.SSLException) {
                    logger.error("----------------------------------------------------------");
                    logger.error("ERRO DE SSL/TLS DETECTADO!");
                    logger.error("Possíveis causas:");
                    logger.error("  1. Certificado SSL inválido ou expirado");
                    logger.error("  2. Versão do protocolo TLS incompatível");
                    logger.error("  3. Configuração incorreta de TLS/SSL");
                    logger.error("  4. Servidor não suporta STARTTLS");
                    logger.error("----------------------------------------------------------");
                    logger.error("Detalhes técnicos:");
                    logStackTrace(e.getCause());
                }
            }

            // Stack trace completo
            logger.error("----------------------------------------------------------");
            logger.error("Stack trace completo:");
            logStackTrace(e);
            logger.error("==========================================================");

            throw new RuntimeException("Falha ao enviar email de teste", e);
        } catch (Exception e) {
            logger.error("==========================================================");
            logger.error("ERRO INESPERADO!");
            logger.error("==========================================================");
            logger.error("Tipo: {}", e.getClass().getName());
            logger.error("Mensagem: {}", e.getMessage());
            logger.error("Stack trace:");
            logStackTrace(e);
            logger.error("==========================================================");

            throw new RuntimeException("Erro inesperado ao testar SMTP", e);
        }
    }

    private Properties criarPropriedadesSmtp() {
        Properties props = new Properties();

        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.ssl.enable", config.getUseSsl());
        props.put("mail.smtp.starttls.enable", config.getUseTls());
        props.put("mail.smtp.host", config.getHost());
        props.put("mail.smtp.port", config.getPort());

        // Configurações adicionais para STARTTLS funcionar corretamente
        if (config.getUseTls()) {
            props.put("mail.smtp.starttls.required", "true");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");
            props.put("mail.smtp.ssl.trust", "*");

            logger.info("Configurações TLS adicionais aplicadas:");
            logger.info("  - STARTTLS obrigatório");
            logger.info("  - Protocolos SSL: TLSv1.2, TLSv1.3");
            logger.info("  - Trust: * (todos os certificados)");
        }

        return props;
    }

    private void logConfiguracoes() {
        logger.info("Configurações SMTP carregadas:");
        logger.info("  Host: {}", config.getHost());
        logger.info("  Porta: {}", config.getPort());
        logger.info("  Usuário: {}", config.getUsername());
        logger.info("  Senha: {}", config.getPassword() != null ? "***CONFIGURADA***" : "***NÃO CONFIGURADA***");
        logger.info("  Usar TLS: {}", config.getUseTls());
        logger.info("  Usar SSL: {}", config.getUseSsl());
        logger.info("  Debug JavaMail: {}", config.getDebug());
        logger.info("----------------------------------------------------------");

        // Validações
        if (config.getHost() == null || config.getHost().isEmpty()) {
            logger.warn("AVISO: Host SMTP não configurado!");
        }
        if (config.getPort() == null) {
            logger.warn("AVISO: Porta SMTP não configurada!");
        }
        if (config.getUsername() == null || config.getUsername().isEmpty()) {
            logger.warn("AVISO: Usuário SMTP não configurado!");
        }
        if (config.getPassword() == null || config.getPassword().isEmpty()) {
            logger.warn("AVISO: Senha SMTP não configurada!");
        }

        // Avisos sobre configurações conflitantes
        if (config.getUseTls() && config.getUseSsl()) {
            logger.warn("AVISO: TLS e SSL estão ambos habilitados! Isso pode causar problemas.");
            logger.warn("Recomendação: Para porta 587, use apenas TLS. Para porta 465, use apenas SSL.");
        }

        if (config.getPort() != null) {
            if (config.getPort() == 587 && !config.getUseTls()) {
                logger.warn("AVISO: Porta 587 geralmente requer TLS (STARTTLS)");
            }
            if (config.getPort() == 465 && !config.getUseSsl()) {
                logger.warn("AVISO: Porta 465 geralmente requer SSL");
            }
        }
    }

    private void logPropriedadesJavaMail(Properties props) {
        logger.info("Propriedades JavaMail configuradas:");
        props.forEach((key, value) -> {
            logger.info("  {} = {}", key, value);
        });
        logger.info("----------------------------------------------------------");
    }

    private String criarCorpoEmail() {
        StringBuilder corpo = new StringBuilder();
        corpo.append("<html><body>");
        corpo.append("<h2>Email de Teste SMTP</h2>");
        corpo.append("<p>Este é um email de teste enviado pelo aplicativo <strong>smtp-server-test</strong>.</p>");
        corpo.append("<h3>Informações do Teste:</h3>");
        corpo.append("<ul>");
        corpo.append("<li><strong>Data/Hora:</strong> ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("</li>");
        corpo.append("<li><strong>Servidor SMTP:</strong> ").append(config.getHost()).append(":").append(config.getPort()).append("</li>");
        corpo.append("<li><strong>TLS Habilitado:</strong> ").append(config.getUseTls() ? "Sim" : "Não").append("</li>");
        corpo.append("<li><strong>SSL Habilitado:</strong> ").append(config.getUseSsl() ? "Sim" : "Não").append("</li>");
        corpo.append("</ul>");
        corpo.append("<p>Se você recebeu este email, significa que a conexão SMTP está funcionando corretamente!</p>");
        corpo.append("<hr>");
        corpo.append("<p style='color: gray; font-size: 12px;'>Este é um email de teste automático. Não é necessário responder.</p>");
        corpo.append("</body></html>");

        return corpo.toString();
    }

    private void logStackTrace(Throwable e) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        logger.error(sw.toString());
    }
}
