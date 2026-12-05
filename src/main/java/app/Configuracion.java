package app;

import dao.CompradorMySQLDAO;
import dao.OrdenSelloMySQLDAO;
import repository.SelloRepository;

public class Configuracion {
    private Configuracion() {
    }

    public static SelloRepository crearRepositorio() {
        return new SelloRepository(new OrdenSelloMySQLDAO(), new CompradorMySQLDAO());
    }
}