package model;

import java.time.LocalDateTime;

public class VendaResumo {
    private final int id;
    private final LocalDateTime dataHora;
    private final String nomeCliente;
    private final String cpf;
    private final double total;

    public VendaResumo(int id, LocalDateTime dataHora, String nomeCliente, String cpf, double total) {
        this.id = id;
        this.dataHora = dataHora;
        this.nomeCliente = nomeCliente;
        this.cpf = cpf;
        this.total = total;
    }

    public int getId() { return id; }
    public LocalDateTime getDataHora() { return dataHora; }
    public String getNomeCliente() { return nomeCliente; }
    public String getCpf() { return cpf; }
    public double getTotal() { return total; }
}