package com.example.calculadorajuros;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {


    private EditText editCapital, editTaxa, editPeriodo;
    private TextView textMontante, textJuros, textDetalhes;
    private Button btnCalcular, btnLimpar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        editCapital = findViewById(R.id.editCapital);
        editTaxa = findViewById(R.id.editTaxa);
        editPeriodo = findViewById(R.id.editPeriodo);
        textMontante = findViewById(R.id.textMontante);
        textJuros = findViewById(R.id.textJuros);
        textDetalhes = findViewById(R.id.textDetalhes);
        btnCalcular = findViewById(R.id.btnCalcular);
        btnLimpar = findViewById(R.id.btnLimpar);


        btnCalcular.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calcularJurosCompostos();
            }
        });

        btnLimpar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                limparTudo();
            }
        });
    }


    private void calcularJurosCompostos() {
        try {

            double capital = getDoubleFromEditText(editCapital, "Capital Inicial");
            double taxa = getDoubleFromEditText(editTaxa, "Taxa de Juros");
            int periodo = getIntFromEditText(editPeriodo, "Período");


            if (capital <= 0) {
                showToast("Capital inicial deve ser maior que zero!");
                return;
            }
            if (taxa <= 0) {
                showToast("Taxa de juros deve ser maior que zero!");
                return;
            }
            if (periodo <= 0) {
                showToast("Período deve ser maior que zero!");
                return;
            }
            if (periodo > 360) {
                showToast("Período máximo é 360 meses (30 anos)!");
                return;
            }



            double taxaDecimal = taxa / 100.0; // Converter % para decimal
            double montante = capital * Math.pow(1 + taxaDecimal, periodo);
            double jurosTotais = montante - capital;


            exibirResultados(capital, montante, jurosTotais);


            exibirDetalhesMensais(capital, taxaDecimal, periodo);

        } catch (Exception e) {
            showToast("Erro no cálculo: " + e.getMessage());
        }
    }


    private void exibirResultados(double capital, double montante, double juros) {
        NumberFormat formatoMoeda = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

        textMontante.setText(formatoMoeda.format(montante));
        textJuros.setText(formatoMoeda.format(juros));


        if (juros > 0) {
            textJuros.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        }
    }


    private void exibirDetalhesMensais(double capital, double taxaDecimal, int periodo) {
        StringBuilder detalhes = new StringBuilder();
        double montanteAtual = capital;

        detalhes.append("MÊS | CAPITAL INICIAL | JUROS | MONTANTE FINAL\n");
        detalhes.append("----|-----------------|-------|----------------\n");

        for (int mes = 1; mes <= periodo; mes++) {
            double jurosMes = montanteAtual * taxaDecimal;
            montanteAtual += jurosMes;


            detalhes.append(String.format("%3d | %15.2f | %5.2f | %15.2f\n",
                    mes, montanteAtual - jurosMes, jurosMes, montanteAtual));


            if (mes >= 12 && periodo > 12) {
                if (mes == 12) {
                    detalhes.append("\n... (mostrando apenas os 12 primeiros meses)\n");
                }
                break;
            }
        }


        detalhes.append("\nRESUMO:\n");
        detalhes.append(String.format("Capital Inicial: R$ %.2f\n", capital));
        detalhes.append(String.format("Taxa Mensal: %.2f%%\n", taxaDecimal * 100));
        detalhes.append(String.format("Período: %d meses\n", periodo));
        detalhes.append(String.format("Montante Final: R$ %.2f\n", montanteAtual));
        detalhes.append(String.format("Juros Totais: R$ %.2f\n", montanteAtual - capital));
        detalhes.append(String.format("Rendimento: %.2f%%\n", ((montanteAtual - capital) / capital) * 100));

        textDetalhes.setText(detalhes.toString());
    }


    private void limparTudo() {
        editCapital.setText("");
        editTaxa.setText("");
        editPeriodo.setText("");
        textMontante.setText("R$ 0,00");
        textJuros.setText("R$ 0,00");
        textDetalhes.setText("Detalhes do cálculo aparecerão aqui...");
        textJuros.setTextColor(getResources().getColor(android.R.color.black));
        showToast("Campos limpos!");
    }


    private double getDoubleFromEditText(EditText editText, String campoNome) {
        String texto = editText.getText().toString().trim();
        if (texto.isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(texto.replace(",", "."));
        } catch (NumberFormatException e) {
            showToast(campoNome + " inválido! Use números.");
            return 0.0;
        }
    }

    private int getIntFromEditText(EditText editText, String campoNome) {
        String texto = editText.getText().toString().trim();
        if (texto.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            showToast(campoNome + " inválido! Use números inteiros.");
            return 0;
        }
    }

    private void showToast(String mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }
}