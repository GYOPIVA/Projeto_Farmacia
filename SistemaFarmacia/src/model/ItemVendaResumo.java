package model;

public class ItemVendaResumo {
    private final String nomeProduto;
    private final int quantidade;
    private final double precoUnitario;

    public ItemVendaResumo(String nomeProduto, int quantidade, double precoUnitario) {
        this.nomeProduto = nomeProduto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public String getNomeProduto() { return nomeProduto; }
    public int getQuantidade() { return quantidade; }
    public double getPrecoUnitario() { return precoUnitario; }
    public double getSubtotal() { return precoUnitario * quantidade; }
}