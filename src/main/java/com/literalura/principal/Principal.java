package com.literalura.principal;

import java.util.List;
import java.util.Scanner;

import com.literalura.dto.DatosLibro;
import com.literalura.dto.DatosRespuesta;
import com.literalura.model.Autor;
import com.literalura.model.Libro;
import com.literalura.repository.AutorRepository;
import com.literalura.repository.LibroRepository;
import com.literalura.service.ConsumoAPI;
import com.literalura.service.ConvierteDatos;

public class Principal {

    private final Scanner teclado = new Scanner(System.in);
    private final ConsumoAPI consumo = new ConsumoAPI();
    private final ConvierteDatos conversor = new ConvierteDatos();
    private final LibroRepository libroRepo;
    private final AutorRepository autorRepo;
    private final String URL = "https://gutendex.com/books/?search=";

    public Principal(LibroRepository libroRepo, AutorRepository autorRepo){
        this.libroRepo = libroRepo;
        this.autorRepo = autorRepo;
    }

    public void muestraMenu(){
        int opcion = -1;
        while(opcion != 0){
            System.out.println("""

                    1 - Buscar libro por titulo
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en determinado anio
                    5 - Listar libros por idioma
                    0 - Salir
                    """);

            opcion = teclado.nextInt();
            teclado.nextLine();

            switch(opcion){
                case 1 -> buscarLibro();
                case 2 -> listarLibros();
                case 3 -> listarAutores();
                case 4 -> autoresVivos();
                case 5 -> librosPorIdioma();
                case 0 -> System.out.println("Cerrando aplicacion...");
                default -> System.out.println("Opcion invalida");
            }
        }
    }

    private void buscarLibro(){
        System.out.println("Escribe el nombre del libro:");
        String titulo = teclado.nextLine();

        String json = consumo.obtenerDatos(URL + titulo.replace(" ", "%20"));
        DatosRespuesta datos = conversor.obtenerDatos(json, DatosRespuesta.class);

        if (datos.resultados().isEmpty()) {
            System.out.println("Libro no encontrado.");
            return;
        }

        DatosLibro datosLibro = datos.resultados().get(0);

        if (datosLibro.autores() == null || datosLibro.autores().isEmpty()) {
            System.out.println("El libro no tiene autor registrado.");
            return;
        }

        // ✅ Crear autor (SIN guardar manualmente)
        Autor autor = new Autor(
                datosLibro.autores().get(0).nombre(),
                datosLibro.autores().get(0).nacimiento(),
                datosLibro.autores().get(0).fallecimiento()
        );

        // ✅ Manejo seguro de idioma
        String idioma = (datosLibro.idiomas() != null && !datosLibro.idiomas().isEmpty())
                ? datosLibro.idiomas().get(0)
                : "desconocido";

        Libro libro = new Libro(
                datosLibro.titulo(),
                idioma,
                datosLibro.descargas(),
                autor
        );

        // ✅ SOLO guardar libro (cascade guarda autor)
        libroRepo.save(libro);

        System.out.println("\nLibro guardado:");
        System.out.println(libro);
    }

    private void listarLibros(){
        List<Libro> libros = libroRepo.findAll();

        if (libros.isEmpty()) {
            System.out.println("No hay libros guardados.");
            return;
        }

        System.out.println("\nLibros registrados:");
        libros.forEach(System.out::println);
    }

    private void listarAutores(){
        List<Autor> autores = autorRepo.findAll();

        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados.");
            return;
        }

        System.out.println("\nAutores registrados:");
        autores.forEach(System.out::println);
    }

    private void autoresVivos(){
        System.out.println("Ingrese el anio:");
        int anio = teclado.nextInt();
        teclado.nextLine();

        List<Autor> autores = autorRepo
                .findByNacimientoLessThanEqualAndFallecimientoGreaterThanEqual(anio, anio);

        if (autores.isEmpty()) {
            System.out.println("No se encontraron autores vivos en ese anio.");
            return;
        }

        System.out.println("\nAutores vivos en " + anio + ":");
        autores.forEach(System.out::println);
    }

    private void librosPorIdioma(){
        System.out.println("Ingrese idioma (es, en, fr, pt):");
        String idioma = teclado.nextLine();

        List<Libro> libros = libroRepo.findByIdioma(idioma);

        if (libros.isEmpty()) {
            System.out.println("No hay libros en ese idioma.");
            return;
        }

        System.out.println("\nLibros en idioma " + idioma + ":");
        libros.forEach(System.out::println);
    }
}