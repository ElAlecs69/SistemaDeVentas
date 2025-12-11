package ui;

import java.time.LocalDateTime;

public class Venta {
    private int id;
    private int customerId;
    private double total;
    private LocalDateTime fecha;

    public Venta(int id, int customerId, double total, LocalDateTime fecha) {
        this.id = id;
        this.customerId = customerId;
        this.total = total;
        this.fecha = fecha;
    }

    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public double getTotal() { return total; }
    public LocalDateTime getFecha() { return fecha; }
}
