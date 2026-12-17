package com.porfolio.portfolio;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PortfolioApplication {

	public static void main(String[] args) {
		// Charger le fichier .env si il existe
		try {
			Dotenv dotenv = Dotenv.configure()
					.ignoreIfMissing() // Ne pas planter si .env n'existe pas
					.load();

			// Le .env ne remplace jamais une variable d'environnement ou une propriété déjà définie
			dotenv.entries().forEach(entry -> {
				if (System.getenv(entry.getKey()) == null && System.getProperty(entry.getKey()) == null) {
					System.setProperty(entry.getKey(), entry.getValue());
				}
			});
		} catch (Exception e) {
			System.out.println("Fichier .env illisible, utilisation des variables d'environnement système");
		}

		SpringApplication.run(PortfolioApplication.class, args);
	}

}
