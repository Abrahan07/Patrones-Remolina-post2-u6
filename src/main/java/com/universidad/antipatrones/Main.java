package com.universidad.antipatrones;

public class Main {
    public static void main(String[] args) {
        ProcesadorPedidos procesador = new ProcesadorPedidos();

        procesador.procesarPedido(new Pedido("P001", "VIP",      1200.0, "VIPEXTRA"));
        procesador.procesarPedido(new Pedido("P002", "VIP",       600.0, "VIP20"));
        procesador.procesarPedido(new Pedido("P003", "PREMIUM",   300.0, "PREM10"));
        procesador.procesarPedido(new Pedido("P004", "ESTANDAR",  150.0, "FIRST50"));
        procesador.procesarPedido(new Pedido("P005", "ESTANDAR",   80.0, null));
    }
}