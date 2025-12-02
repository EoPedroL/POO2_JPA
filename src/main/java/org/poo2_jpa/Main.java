package org.poo2_jpa;

import org.poo2_jpa.dao.DespesasDAO;
import org.poo2_jpa.dao.DespesasDAO;
import org.poo2_jpa.model.Despesas;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        DespesasDAO dao = new DespesasDAO();

        // 1. Testando Salvar
        Despesas d1 = new Despesas(0L, "Pizza", 50.00, LocalDate.now(), "Alimentação");
        dao.salvar(d1);
        System.out.println("Despesa salva!");

        // 2. Testando Listar
        System.out.println("\n--- Lista de Despesas ---");
        for (Despesas d : dao.listarTodas()) {
            System.out.println(d.getDescricao() + " - R$ " + d.getValor());
        }

        // 3. Testando o Total
        System.out.println("\nTotal gasto: R$ " + dao.calcularTotalDespesas());
    }
}