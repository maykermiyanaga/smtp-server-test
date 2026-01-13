package br.com.mayker.smtp_server_test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class SmtpServerTestApplication implements CommandLineRunner {

	private static final Logger logger = LoggerFactory.getLogger(SmtpServerTestApplication.class);

	@Autowired
	private SmtpTester smtpTester;

	public static void main(String[] args) {
		SpringApplication.run(SmtpServerTestApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		logger.info("");
		logger.info("##########################################");
		logger.info("###   SMTP SERVER TEST APPLICATION     ###");
		logger.info("##########################################");
		logger.info("");

		try {
			smtpTester.enviarEmailTeste();
			logger.info("");
			logger.info("##########################################");
			logger.info("###   TESTE CONCLUÍDO COM SUCESSO!    ###");
			logger.info("##########################################");
			logger.info("");
			System.exit(0);
		} catch (Exception e) {
			logger.error("");
			logger.error("##########################################");
			logger.error("###   TESTE FALHOU!                   ###");
			logger.error("##########################################");
			logger.error("");
			System.exit(1);
		}
	}

}
