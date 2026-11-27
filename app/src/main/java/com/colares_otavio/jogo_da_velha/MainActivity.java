package com.colares_otavio.jogo_da_velha;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity principal responsável por gerenciar a lógica e a interface do jogo da velha.
 */
public class MainActivity extends AppCompatActivity {

    // Constantes numéricas para popular o tabuleiro e facilitar a verificação da vitória
    private final static int X = 1;
    private final static int O = 5;
    private final static int VAZIO = 0; // Nova constante para representar espaço vazio

    // Constantes para os tipos de vitória
    private final static int VIT_NENHUMA = 0;
    private final static int VIT_HOR = 1;
    private final static int VIT_VER = 2;
    private final static int VIT_DP = 3;
    private final static int VIT_DS = 4;

    /** Cor do texto da mensagem do jogo (#2D4861). */
    private final static int COR_TEXTO_MENSAGEM = Color.parseColor("#2D4861");

    /** Cor azul padrão do fundo dos botões (#4496D9). */
    private final static int COR_PADRAO_BOTAO = Color.parseColor("#4496D9");

    /** Matriz 3x3 de inteiros para controle interno das jogadas do backend. */
    private int[][] tab = new int[3][3];

    /** Matriz 3x3 com as referências visuais dos botões do tabuleiro. */
    private final Button[][] botoes = new Button[3][3];

    /** Armazena a cor padrão de fundo dos botões (#4496D9) para restauração. */
    private ColorStateList corPadraoBotao;

    /** Indica o turno atual: {@code true} para Jogador X, {@code false} para Jogador O. */
    private boolean jogador = true; // Começa com o jogador X

    /** Contabiliza o número de jogadas realizadas no jogo (máximo de 9). */
    private int jogadas = 0;

    /** Indica se o jogo foi finalizado por vitória ou empate. */
    private boolean jogoFinalizado = false;

    /** Componente TextView para exibir mensagens de status do jogo. */
    private TextView tvMsg;

    /** Botão para reiniciar a partida ao término do jogo. */
    private Button btnReiniciar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Vinculação dos componentes da interface
        tvMsg = findViewById(R.id.tvMsg);
        btnReiniciar = findViewById(R.id.btn_reiniciar);

        // Configura a cor do texto da mensagem
        tvMsg.setTextColor(COR_TEXTO_MENSAGEM);

        // CORREÇÃO APLICADA AQUI: Vinculação usando o ID correto do XML (tableBoard)
        TableLayout tlTabuleiro = findViewById(R.id.tableBoard);

        // Loop passando pelas linhas e colunas estruturadas no layout para mapear os botões
        for (int i = 0; i < 3; i++) {
            TableRow tr = (TableRow) tlTabuleiro.getChildAt(i);
            for (int j = 0; j < 3; j++) {
                botoes[i][j] = (Button) tr.getChildAt(j);
            }
        }

        // Define a cor azul padrão (#4496D9) do fundo dos botões
        corPadraoBotao = ColorStateList.valueOf(COR_PADRAO_BOTAO);

        // Listener para o botão de reiniciar o jogo
        btnReiniciar.setOnClickListener(v -> reiniciarJogo());
    }

    /**
     * Trata o clique nos botões do tabuleiro associados via declarativo android:onClick="onClickBotao" no XML.
     *
     * @param view O Button clicado.
     */
    public void onClickBotao(View view) {
        Button bClicado = (Button) view;

        // Se o jogo já terminou ou a célula já foi preenchida, ignora a jogada
        if (jogoFinalizado || !bClicado.getText().toString().isEmpty()) {
            return;
        }

        // Extrai as coordenadas i e j a partir da tag="i,j" do botão
        String tag = (String) bClicado.getTag();
        if (tag == null || !tag.contains(",")) {
            return;
        }

        String[] pos = tag.split(",");
        int i = Integer.parseInt(pos[0]);
        int j = Integer.parseInt(pos[1]);

        jogadas++;

        // Altera a cor do fundo do botão para cinza ao selecionar
        bClicado.setBackgroundTintList(ColorStateList.valueOf(Color.GRAY));

        int valorAtual;
        if (jogador) { // Jogada do X
            tab[i][j] = X;
            valorAtual = X;
            bClicado.setTextColor(Color.BLUE);
            bClicado.setText("X");
            bClicado.setEnabled(false);
            tvMsg.setTextColor(COR_TEXTO_MENSAGEM);
            tvMsg.setText(getString(R.string.vez_jogador_o));
        } else { // Jogada da O
            tab[i][j] = O;
            valorAtual = O;
            bClicado.setTextColor(Color.RED);
            bClicado.setText("O");
            bClicado.setEnabled(false);
            tvMsg.setTextColor(COR_TEXTO_MENSAGEM);
            tvMsg.setText(getString(R.string.vez_jogador_x));
        }

        // Verifica condição de vitória usando a soma matemática e captura o tipo
        int tipoVitoria = verificarVitoria(valorAtual);

        if (tipoVitoria != VIT_NENHUMA) {
            String vitorioso = jogador ? "X" : "O";
            String direcao = "";

            switch (tipoVitoria) {
                case VIT_HOR: direcao = "na horizontal"; break;
                case VIT_VER: direcao = "na vertical"; break;
                case VIT_DP: direcao = "na diagonal principal"; break;
                case VIT_DS: direcao = "na diagonal secundária"; break;
            }

            finalizarJogo("Vitória " + direcao + " do " + vitorioso);
        } else if (jogadas == 9) {
            finalizarJogo(getString(R.string.empate_deu_velha));
        }

        // Alterna o turno para o próximo jogador SEMPRE, garantindo que
        // o perdedor ou o próximo da fila inicie a próxima partida.
        jogador = !jogador;
    }

    /**
     * Verifica todas as combinações (linhas, colunas e diagonais) usando a soma dos valores da matriz tab[][].
     * @param valorSimbolo O valor numérico do jogador atual (X=1 ou O=5).
     * @return Uma constante indicando o tipo de vitória ou 0 se não houver.
     */
    private int verificarVitoria(int valorSimbolo) {
        int somaEsperada = valorSimbolo * 3;

        // Verifica Linhas
        for (int i = 0; i < 3; i++) {
            if (tab[i][0] + tab[i][1] + tab[i][2] == somaEsperada) {
                destacarVitoria(i, 0, i, 1, i, 2);
                return VIT_HOR;
            }
        }

        // Verifica Colunas
        for (int j = 0; j < 3; j++) {
            if (tab[0][j] + tab[1][j] + tab[2][j] == somaEsperada) {
                destacarVitoria(0, j, 1, j, 2, j);
                return VIT_VER;
            }
        }

        // Verifica Diagonal Principal
        if (tab[0][0] + tab[1][1] + tab[2][2] == somaEsperada) {
            destacarVitoria(0, 0, 1, 1, 2, 2);
            return VIT_DP;
        }

        // Verifica Diagonal Secundária
        if (tab[0][2] + tab[1][1] + tab[2][0] == somaEsperada) {
            destacarVitoria(0, 2, 1, 1, 2, 0);
            return VIT_DS;
        }

        return VIT_NENHUMA;
    }

    /**
     * Pinta as três casas que deram a vitória para o jogador de verde.
     */
    private void destacarVitoria(int x1, int y1, int x2, int y2, int x3, int y3) {
        ColorStateList corVerde = ColorStateList.valueOf(Color.parseColor("#80E27E"));
        botoes[x1][y1].setBackgroundTintList(corVerde);
        botoes[x2][y2].setBackgroundTintList(corVerde);
        botoes[x3][y3].setBackgroundTintList(corVerde);
    }

    /**
     * Finaliza a partida exibindo o texto de vitória/empate, desativando os botões e mostrando o botão de reinício.
     */
    private void finalizarJogo(String mensagemFinal) {
        tvMsg.setTextColor(COR_TEXTO_MENSAGEM);
        tvMsg.setText(mensagemFinal);
        Toast.makeText(this, mensagemFinal, Toast.LENGTH_SHORT).show();
        jogoFinalizado = true;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                botoes[i][j].setEnabled(false);
            }
        }

        btnReiniciar.setVisibility(View.VISIBLE);
    }

    /**
     * Limpa a matriz backend, reseta contadores, restaura a cor/textos e prepara nova partida.
     */
    private void reiniciarJogo() {
        jogadas = 0;
        jogoFinalizado = false;

        tvMsg.setTextColor(COR_TEXTO_MENSAGEM);
        // Ajusta a mensagem da tela baseada em quem será o próximo a jogar
        if (jogador) {
            tvMsg.setText(getString(R.string.vez_jogador_x));
        } else {
            tvMsg.setText(getString(R.string.vez_jogador_o));
        }

        btnReiniciar.setVisibility(View.GONE);

        // Reaproveita a mesma matriz e botões, zerando com VAZIO
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                tab[i][j] = VAZIO;
                botoes[i][j].setText("");
                if (corPadraoBotao != null) {
                    botoes[i][j].setBackgroundTintList(corPadraoBotao);
                }
                botoes[i][j].setEnabled(true);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);

        outState.putInt("jogadas", jogadas);
        outState.putBoolean("jogador", jogador);
        outState.putBoolean("jogoFinalizado", jogoFinalizado);

        // Achata a matriz tab 3x3 em um array unidimensional de 9 posições
        int[] tabFlat = new int[9];
        boolean[] estados = new boolean[9];
        CharSequence[] textos = new CharSequence[9];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int index = i * 3 + j;
                tabFlat[index] = tab[i][j];
                estados[index] = botoes[i][j].isEnabled();
                textos[index] = botoes[i][j].getText();
            }
        }

        outState.putIntArray("tabFlat", tabFlat);
        outState.putBooleanArray("estados", estados);
        outState.putCharSequenceArray("textos", textos);
        outState.putCharSequence("mensagem", tvMsg.getText());
        outState.putInt("btnReiniciarVisibilidade", btnReiniciar.getVisibility());
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);

        jogadas = savedInstanceState.getInt("jogadas");
        jogador = savedInstanceState.getBoolean("jogador");
        jogoFinalizado = savedInstanceState.getBoolean("jogoFinalizado");

        int[] tabFlat = savedInstanceState.getIntArray("tabFlat");
        boolean[] estados = savedInstanceState.getBooleanArray("estados");
        CharSequence[] textos = savedInstanceState.getCharSequenceArray("textos");

        if (tabFlat != null && estados != null && textos != null) {
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    int index = i * 3 + j;
                    tab[i][j] = tabFlat[index];
                    botoes[i][j].setText(textos[index]);
                    botoes[i][j].setEnabled(estados[index]);

                    if (tab[i][j] == X) {
                        botoes[i][j].setTextColor(Color.BLUE);
                        botoes[i][j].setBackgroundTintList(ColorStateList.valueOf(Color.GRAY));
                    } else if (tab[i][j] == O) {
                        botoes[i][j].setTextColor(Color.RED);
                        botoes[i][j].setBackgroundTintList(ColorStateList.valueOf(Color.GRAY));
                    } else if (corPadraoBotao != null) {
                        botoes[i][j].setBackgroundTintList(corPadraoBotao);
                    }
                }
            }
        }

        tvMsg.setTextColor(COR_TEXTO_MENSAGEM);
        tvMsg.setText(savedInstanceState.getCharSequence("mensagem"));
        btnReiniciar.setVisibility(savedInstanceState.getInt("btnReiniciarVisibilidade"));
    }
}