import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// CLASES ABSTRACTAS E HIJOS (USUARIOS Y MATERIALES)

abstract class Usuario {
    private String nombre;
    private String direccion;
    private String telefono;
    private String email;
    private LocalDate fechaNacimiento;

    public Usuario(String nombre, String direccion, String telefono, String email, LocalDate fechaNacimiento) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getNombre() { return nombre; }
    public abstract boolean puedePrestar(int prestamosActivos);
}

class UsuarioInfantil extends Usuario {
    private static final int LIMITE_PRESTAMOS = 2;

    public UsuarioInfantil(String nombre, String direccion, String telefono, String email, LocalDate fechaNacimiento) {
        super(nombre, direccion, telefono, email, fechaNacimiento);
    }

    @Override
    public boolean puedePrestar(int prestamosActivos) {
        return prestamosActivos < LIMITE_PRESTAMOS;
    }
}

class UsuarioAdulto extends Usuario {
    private static final int LIMITE_PRESTAMOS = 5;

    public UsuarioAdulto(String nombre, String direccion, String telefono, String email, LocalDate fechaNacimiento) {
        super(nombre, direccion, telefono, email, fechaNacimiento);
    }

    @Override
    public boolean puedePrestar(int prestamosActivos) {
        return prestamosActivos < LIMITE_PRESTAMOS;
    }
}

abstract class Material {
    private String signatura;
    private String titulo;
    private int anioPublicacion;
    private boolean disponible;

    public Material(String signatura, String titulo, int anioPublicacion) {
        this.signatura = signatura;
        this.titulo = titulo;
        this.anioPublicacion = anioPublicacion;
        this.disponible = true; // Por defecto está libre
    }

    public String getTitulo() { return titulo; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}

class Libro extends Material {
    private String isbn;
    private int numPaginas;
    private String editorial;

    public Libro(String signatura, String titulo, int anioPublicacion, String isbn, int numPaginas, String editorial) {
        super(signatura, titulo, anioPublicacion);
        this.isbn = isbn;
        this.numPaginas = numPaginas;
        this.editorial = editorial;
    }
}


// LOGICA DE NEGOCIO (PRESTAMOS, RESERVAS, SANCIONES)

class Prestamo {
    private Usuario usuario;
    private Material material;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucionPrevista;
    private LocalDate fechaDevolucionReal;
    private boolean renovado;

    public Prestamo(Usuario usuario, Material material) {
        this.usuario = usuario;
        this.material = material;
        this.fechaPrestamo = LocalDate.now();
        this.fechaDevolucionPrevista = this.fechaPrestamo.plusDays(15);
        this.renovado = false;
        material.setDisponible(false); // Al prestarse, ya no está libre
    }

    public boolean renovar(boolean tieneReservas) {
        if (!this.renovado && !tieneReservas) {
            this.fechaDevolucionPrevista = this.fechaDevolucionPrevista.plusDays(15);
            this.renovado = true;
            System.out.println("El prestamo de '" + material.getTitulo() + "' se ha renovado 15 dias mas.");
            return true;
        }
        System.out.println("No se puede renovar '" + material.getTitulo() + "'.");
        return false;
    }

    public Sancion registrarDevolucion(LocalDate fechaReal) {
        this.fechaDevolucionReal = fechaReal;
        this.material.setDisponible(true); // Vuelve a estar libre

        // Si se devuelve tarde, calculamos la multa automática
        if (fechaDevolucionReal.isAfter(fechaDevolucionPrevista)) {
            long diasRetraso = ChronoUnit.DAYS.between(fechaDevolucionPrevista, fechaDevolucionReal);
            return new Sancion(this, diasRetraso);
        }
        return null;
    }

    public Usuario getUsuario() { return usuario; }
    public Material getMaterial() { return material; }
}

class Sancion {
    private Prestamo prestamo;
    private double importe;
    private boolean pagada;

    public Sancion(Prestamo prestamo, long diasRetraso) {
        this.prestamo = prestamo;
        this.importe = diasRetraso * 0.50; // 0,50€ por día de retraso
        this.pagada = false;
    }

    public void pagar() { this.pagada = true; }
    
    public void mostrarInfoSancion() {
        System.out.println("ALERTA: Sancion para " + prestamo.getUsuario().getNombre() + 
                           " por devolver tarde '" + prestamo.getMaterial().getTitulo() + 
                           "'. Importe: " + importe + "€");
    }
}

// CLASE PRINCIPAL PARA PROBAR QUE TODO FUNCIONA

public class Main {
    public static void main(String[] args) {
        // 1. Creamos los usuarios (un menor y un adulto)
        Usuario alumnoInfantil = new UsuarioInfantil("Lucas Gomez", "Calle Luna 4", "600111222", "lucas@email.com", LocalDate.of(2015, 5, 10));
        Usuario alumnoAdulto = new UsuarioAdulto("Laura Martinez", "Av. Constitucion 12", "655444333", "laura@email.com", LocalDate.of(1995, 8, 25));

        // 2. Creamos un libro
        Material libroJava = new Libro("REF-001", "Aprende Java en 21 dias", 2023, "978-1234567890", 400, "Anaya");

        System.out.println("--- simulando un prestamo basico ---");
        // Lucas se lleva el libro
        Prestamo p1 = new Prestamo(alumnoInfantil, libroJava);
        System.out.println(alumnoInfantil.getNombre() + " se ha llevado el libro: " + libroJava.getTitulo());
        System.out.println("¿El libro sigue disponible?: " + libroJava.isDisponible());

        // Intentamos renovar (primera vez, debería dejar)
        p1.renovar(false);

        System.out.println("\n--- simulando una devolucion con retraso (multa) ---");
        // Simulamos que lo devuelve 5 días tarde de la fecha prevista
        LocalDate fechaConRetraso = LocalDate.now().plusDays(25); // (15 normales + 10 extra por retraso)
        Sancion multa = p1.registrarDevolucion(fechaConRetraso);

        if (multa != null) {
            multa.mostrarInfoSancion();
        }
        System.out.println("¿El libro vuelve a estar disponible?: " + libroJava.isDisponible());
    }
}