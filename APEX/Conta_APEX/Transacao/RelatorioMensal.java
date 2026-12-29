package Conta_APEX.Transacao;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;

public class RelatorioMensal {

    private final YearMonth mes;
    private final BigDecimal totalReceitas;
    private final BigDecimal totalDespesas;
    private final BigDecimal resultado;
    private final Map<String, BigDecimal> gastosPorCategoria;

    public RelatorioMensal(YearMonth mes, BigDecimal totalReceitas,
            BigDecimal totalDespesas,
            Map<String, BigDecimal> gastosPorCategoria) {
        this.mes = mes;
        this.totalReceitas = totalReceitas;
        this.totalDespesas = totalDespesas;
        this.resultado = totalReceitas.subtract(totalDespesas);
        this.gastosPorCategoria = gastosPorCategoria;
    }

    public YearMonth getMes() {
        return mes;
    }

    public BigDecimal getTotalReceitas() {
        return totalReceitas;
    }

    public BigDecimal getTotalDespesas() {
        return totalDespesas;
    }

    public BigDecimal getResultado() {
        return resultado;
    }

    public Map<String, BigDecimal> getGastosPorCategoria() {
        return gastosPorCategoria;
    }
}