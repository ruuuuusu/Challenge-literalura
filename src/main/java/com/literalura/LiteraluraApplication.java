package com.literalura;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.literalura.principal.Principal;
import com.literalura.repository.AutorRepository;
import com.literalura.repository.LibroRepository;

@SpringBootApplication
public class LiteraluraApplication {

    public static void main(String[] args) {

        var context = SpringApplication.run(LiteraluraApplication.class, args);

        LibroRepository libroRepo = context.getBean(LibroRepository.class);
        AutorRepository autorRepo = context.getBean(AutorRepository.class);

        Principal principal = new Principal(libroRepo, autorRepo);
        principal.muestraMenu();
    }
}