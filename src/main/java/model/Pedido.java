package model;

public class Pedido {
    private String codigo;
    private String produto;
    private int quantidade;
    private double valor;
    private String status;

    
    public Pedido() {}

    public Pedido(String codigo, String produto, int quantidade, double valor, String status) {
        this.codigo = codigo;
        this.produto = produto;
        this.quantidade = quantidade;
        this.valor = valor;
        this.status = status;
    }

    // Getters e Setters
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getProduto() { return produto; }
    public void setProduto(String produto) { this.produto = produto; }

    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Pedido{" + "codigo='" + codigo + '\'' + ", produto='" + produto + '\'' +
                ", quantidade=" + quantidade + ", valor=" + valor + ", status='" + status + '\'' + '}';
    }
}
