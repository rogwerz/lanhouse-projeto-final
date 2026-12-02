package lanHouse.main;

import java.util.Scanner;
import java.util.Timer;
import java.util.TimerTask;
import lanHouse.dto.SessaoDTO;
import lanHouse.excessoes.LanHouseException;
import lanHouse.fachada.LanHouseFacade;

/**
 * Classe principal do projeto: conecta ao banco, liga o temporizador e abre o menu.
 */
public class Main {
    public static void main(String[] args) {
        LanHouseFacade fachada;
        try {
            fachada = new LanHouseFacade(); // Conecta ao MySQL e carrega os computadores
        } catch (LanHouseException e) {
            System.out.println(e.getMessage());
            System.out.println("Verifique se o MySQL esta ligado e se o script banco.sql foi executado.");
            return;
        }

        Scanner scanner = new Scanner(System.in);
        Timer temporizador = iniciarTemporizador(fachada);
        new MenuConsole(fachada, scanner).iniciar();
        temporizador.cancel();
        scanner.close();
    }

    /**
     * Verifica a cada segundo, em paralelo ao menu, se alguma sessão esgotou o tempo.
     * Isso é necessário porque o menu fica parado esperando o atendente digitar.
     * O TimerTask é uma classe interna anônima.
     */
    private static Timer iniciarTemporizador(LanHouseFacade fachada) {
        Timer temporizador = new Timer(true); // true: não impede o programa de fechar
        temporizador.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    for (SessaoDTO s : fachada.encerrarSessoesExpiradas()) {
                        System.out.println("\n[AVISO] Tempo esgotado no PC " + s.numeroPc() + ". " + s);
                    }
                } catch (LanHouseException e) {
                    System.out.println(e.getMessage());
                }
            }
        }, 1000, 1000);
        return temporizador;
    }
}
