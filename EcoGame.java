import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;
import java.util.Collections;

public class EcoGame extends JPanel implements ActionListener, KeyListener {

    static final int TELA_W = 1100;
    static final int TELA_H = 780;
    static final int MAPA_W = 5000;
    static final int MAPA_H = 5000;

    // Camera
    private float camX, camY;

    // Jogador
    private float px, py;
    private int pW = 36, pH = 48;
    private int pVidaMax = 100, pVida = 100;
    private boolean indoEsquerda = false;
    private int frameAnim = 0, contFrame = 0;
    private boolean movCima, movBaixo, movEsq, movDir;
    private int xpAtual = 0, xpProxNivel = 20;
    private int nivelJogador = 1;
    private float pVelBase = 3.2f;
    private int invencivel = 0;
    private int armor = 0;

    // Armas
    private int[] armaNivel = {1, 0, 0, 0, 0};
    private int[] armaCooldownMax = {45, 120, 90, 150, 100};
    private int[] armaCooldown = {0, 0, 0, 0, 0};
    private String[] armaNomes = {"Folha Cortante", "Aura Reciclagem", "Garrafa Orbitante", "Raio Verde", "Chuva Ecologica"};
    private String[] armaDesc = {
        "Dispara folhas cortantes no inimigo mais proximo",
        "Pulso de energia verde causa dano em area",
        "Garrafas giratorias que orbitam e destroem",
        "Laser ecologico que atravessa tudo",
        "Gotas purificadoras caem do ceu"
    };
    private Color[] armaCores = {
        new Color(80, 220, 80), new Color(100, 255, 100),
        new Color(100, 200, 255), new Color(50, 255, 50),
        new Color(100, 180, 255)
    };

    private ArrayList<Projetil> projeteis = new ArrayList<>();
    private float orbitaAngulo = 0;
    private float raioAnguloAtivo = -1;
    private int raioTimer = 0;
    private int auraTimer = 0;

    // Inimigos
    private ArrayList<Inimigo> inimigos = new ArrayList<>();

    // Waves
    private int waveAtual = 0;
    private int waveTimer = 0;
    private int waveDuracao = 1800;
    private int waveIntervalo = 0;
    private boolean entreWaves = false;
    private int spawnTimer = 0;
    private int spawnRate = 60;
    private int inimigosPorSpawn = 1;
    private boolean bossAtivo = false;
    private int bossWaveIntervalo = 5;

    // XP Gems
    private ArrayList<XPGem> xpGems = new ArrayList<>();

    // Particulas e mensagens
    private ArrayList<Particula> particulas = new ArrayList<>();
    private ArrayList<MsgFlutuante> mensagens = new ArrayList<>();

    // Mapa cidade detalhado
    private ArrayList<int[]> predios = new ArrayList<>();
    private ArrayList<int[]> carros = new ArrayList<>();
    private ArrayList<int[]> postes = new ArrayList<>();
    private ArrayList<int[]> arvoresUrbanas = new ArrayList<>();
    private ArrayList<int[]> semaforos = new ArrayList<>();
    private ArrayList<int[]> bueiros = new ArrayList<>();
    private ArrayList<int[]> lixeiras = new ArrayList<>();
    private ArrayList<int[]> bancos = new ArrayList<>();
    private ArrayList<int[]> parques = new ArrayList<>();
    private ArrayList<int[]> faixasPedestre = new ArrayList<>();
    private ArrayList<int[]> hidrantes = new ArrayList<>();
    private ArrayList<int[]> placas = new ArrayList<>();

    // Estado
    private boolean jogoIniciado = false;
    private boolean jogoPausado = false;
    private boolean gameOver = false;
    private boolean escolhendoUpgrade = false;
    private int[] opcoesUpgrade = new int[3];
    private int upgradeSelecionado = 0;

    // Stats
    private int totalKills = 0;
    private int tempoJogo = 0;
    private int contTempo = 0;
    private int danoTotal = 0;
    private int maxCombo = 0;
    private int comboAtual = 0;
    private int comboTimer = 0;

    // Kill feed
    private ArrayList<String> killFeed = new ArrayList<>();
    private ArrayList<Integer> killFeedTimer = new ArrayList<>();

    private Timer timer;
    private Random rand = new Random();

    // Nomes dos inimigos
    private String[] nomeInimigos = {
        "Saco de Lixo", "Lata Amassada", "Garrafa Toxica", "Pneu Rolante",
        "Bateria Venenosa", "Gosma de Esgoto", "Sacola Fantasma", "Copo Quebrado",
        "Papel Cortante", "Pilha Radioativa", "Oleo Escorregadio", "Entulho Pesado"
    };

    public EcoGame() {
        setPreferredSize(new Dimension(TELA_W, TELA_H));
        setFocusable(true);
        addKeyListener(this);
        px = MAPA_W / 2f;
        py = MAPA_H / 2f;
        gerarCidade();
        timer = new Timer(16, this);
        timer.start();
    }

    // ======================= GERACAO DE MAPA =======================
    private void gerarCidade() {
        // Predios nos blocos entre as ruas
        for (int bx = 70; bx < MAPA_W - 100; bx += 250) {
            for (int by = 70; by < MAPA_H - 100; by += 250) {
                if (rand.nextInt(100) < 70) {
                    int pw = 50 + rand.nextInt(80);
                    int ph = 50 + rand.nextInt(90);
                    int ox = rand.nextInt(40);
                    int oy = rand.nextInt(40);
                    predios.add(new int[]{bx + ox, by + oy, pw, ph, rand.nextInt(6)});
                }
            }
        }

        // Parques (areas verdes)
        for (int i = 0; i < 8; i++) {
            int ppx = 300 + rand.nextInt(MAPA_W - 600);
            int ppy = 300 + rand.nextInt(MAPA_H - 600);
            parques.add(new int[]{ppx, ppy, 120 + rand.nextInt(100), 80 + rand.nextInt(60)});
        }

        // Carros estacionados nas ruas
        for (int i = 0; i < 80; i++) {
            int lane = rand.nextInt(MAPA_W / 250) * 250;
            carros.add(new int[]{
                lane + 5 + rand.nextInt(30),
                rand.nextInt(MAPA_H - 60) + 30,
                rand.nextInt(6)
            });
        }

        // Postes de luz ao longo das ruas
        for (int x = 55; x < MAPA_W; x += 250) {
            for (int y = 80; y < MAPA_H; y += 120) {
                if (rand.nextInt(100) < 60)
                    postes.add(new int[]{x, y});
            }
        }

        // Arvores urbanas nas calcadas
        for (int i = 0; i < 100; i++) {
            arvoresUrbanas.add(new int[]{
                rand.nextInt(MAPA_W - 40) + 20,
                rand.nextInt(MAPA_H - 40) + 20,
                rand.nextInt(3)
            });
        }

        // Semaforos nos cruzamentos
        for (int x = 0; x < MAPA_W; x += 250) {
            for (int y = 0; y < MAPA_H; y += 250) {
                if (rand.nextInt(100) < 40)
                    semaforos.add(new int[]{x + 45, y + 45, rand.nextInt(3)});
            }
        }

        // Bueiros
        for (int i = 0; i < 50; i++) {
            bueiros.add(new int[]{
                rand.nextInt(MAPA_W - 20) + 10,
                rand.nextInt(MAPA_H - 20) + 10
            });
        }

        // Lixeiras
        for (int i = 0; i < 40; i++) {
            lixeiras.add(new int[]{
                rand.nextInt(MAPA_W - 20) + 10,
                rand.nextInt(MAPA_H - 20) + 10,
                rand.nextInt(3)
            });
        }

        // Bancos de praca
        for (int i = 0; i < 25; i++) {
            bancos.add(new int[]{
                rand.nextInt(MAPA_W - 30) + 15,
                rand.nextInt(MAPA_H - 20) + 10
            });
        }

        // Faixas de pedestre nos cruzamentos
        for (int x = 0; x < MAPA_W; x += 250) {
            for (int y = 0; y < MAPA_H; y += 250) {
                faixasPedestre.add(new int[]{x, y});
            }
        }

        // Hidrantes
        for (int i = 0; i < 30; i++) {
            hidrantes.add(new int[]{
                rand.nextInt(MAPA_W - 20) + 10,
                rand.nextInt(MAPA_H - 20) + 10
            });
        }

        // Placas de rua
        for (int i = 0; i < 20; i++) {
            placas.add(new int[]{
                rand.nextInt(MAPA_W - 20) + 10,
                rand.nextInt(MAPA_H - 20) + 10,
                rand.nextInt(4)
            });
        }
    }

    // ======================= GAME LOOP =======================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!jogoIniciado || jogoPausado || gameOver || escolhendoUpgrade) {
            repaint();
            return;
        }

        atualizarJogador();
        atualizarCamera();
        atualizarWaves();
        atualizarInimigos();
        atualizarArmas();
        atualizarProjeteis();
        atualizarXPGems();
        atualizarParticulas();
        atualizarCombo();
        atualizarKillFeed();

        if (invencivel > 0) invencivel--;
        contTempo++;
        if (contTempo % 60 == 0) tempoJogo++;

        repaint();
    }

    private void atualizarJogador() {
        float vel = pVelBase;
        float dx = 0, dy = 0;
        if (movCima) dy -= 1;
        if (movBaixo) dy += 1;
        if (movEsq) { dx -= 1; indoEsquerda = true; }
        if (movDir) { dx += 1; indoEsquerda = false; }
        if (dx != 0 && dy != 0) { dx *= 0.707f; dy *= 0.707f; }
        px += dx * vel; py += dy * vel;
        px = Math.max(15, Math.min(MAPA_W - pW - 15, px));
        py = Math.max(15, Math.min(MAPA_H - pH - 15, py));
        if (dx != 0 || dy != 0) { contFrame++; if (contFrame % 7 == 0) frameAnim = (frameAnim + 1) % 4; }
        else frameAnim = 0;
    }

    private void atualizarCamera() {
        camX = px - TELA_W / 2f; camY = py - TELA_H / 2f;
        camX = Math.max(0, Math.min(MAPA_W - TELA_W, camX));
        camY = Math.max(0, Math.min(MAPA_H - TELA_H, camY));
    }

    private void atualizarCombo() {
        if (comboTimer > 0) {
            comboTimer--;
            if (comboTimer <= 0) {
                if (comboAtual > maxCombo) maxCombo = comboAtual;
                comboAtual = 0;
            }
        }
    }

    private void atualizarKillFeed() {
        Iterator<Integer> it = killFeedTimer.iterator();
        int idx = 0;
        while (it.hasNext()) {
            int t = it.next();
            killFeedTimer.set(idx, t - 1);
            if (t <= 0) { it.remove(); killFeed.remove(idx); }
            else idx++;
        }
    }

    // ======================= WAVES =======================
    private void atualizarWaves() {
        if (entreWaves) {
            waveIntervalo--;
            if (waveIntervalo <= 0) {
                entreWaves = false; waveAtual++; waveTimer = 0;
                ajustarDificuldade();
            }
            return;
        }
        waveTimer++; spawnTimer++;
        if (spawnTimer >= spawnRate) { spawnTimer = 0; spawnInimigos(); }
        if (waveTimer >= waveDuracao) {
            entreWaves = true; waveIntervalo = 180;
            if ((waveAtual + 1) % bossWaveIntervalo == 0) spawnBoss();
        }
    }

    private void ajustarDificuldade() {
        spawnRate = Math.max(10, 55 - waveAtual * 3);
        inimigosPorSpawn = 1 + waveAtual / 2;
        waveDuracao = 1800 + waveAtual * 180;
    }

    private void spawnInimigos() {
        for (int i = 0; i < inimigosPorSpawn; i++) {
            float ang = rand.nextFloat() * (float)(Math.PI * 2);
            float dist = 500 + rand.nextFloat() * 250;
            float sx = px + (float) Math.cos(ang) * dist;
            float sy = py + (float) Math.sin(ang) * dist;
            sx = Math.max(20, Math.min(MAPA_W - 40, sx));
            sy = Math.max(20, Math.min(MAPA_H - 40, sy));
            int tipo = Math.min(11, rand.nextInt(Math.min(12, 2 + waveAtual)));
            inimigos.add(new Inimigo(sx, sy, tipo, waveAtual));
        }
    }

    private void spawnBoss() {
        float ang = rand.nextFloat() * (float)(Math.PI * 2);
        float sx = px + (float) Math.cos(ang) * 600;
        float sy = py + (float) Math.sin(ang) * 600;
        sx = Math.max(50, Math.min(MAPA_W - 80, sx));
        sy = Math.max(50, Math.min(MAPA_H - 80, sy));

        int bossType = (waveAtual / bossWaveIntervalo) % 3;
        Inimigo boss = new Inimigo(sx, sy, bossType, waveAtual);
        boss.isBoss = true;
        boss.tamanho = 65 + bossType * 10;
        boss.dano = 15 + waveAtual * 2;
        boss.xpDrop = 60 + waveAtual * 5;

        switch (bossType) {
            case 0: // Lixao Toxico
                boss.vida = 300 + waveAtual * 60;
                boss.velocidade = 0.8f;
                boss.bossNome = "LIXAO TOXICO";
                break;
            case 1: // Caminhao de Lixo
                boss.vida = 500 + waveAtual * 80;
                boss.velocidade = 0.5f;
                boss.bossNome = "CAMINHAO DE LIXO";
                break;
            case 2: // Nuvem de Poluicao
                boss.vida = 250 + waveAtual * 50;
                boss.velocidade = 1.5f;
                boss.bossNome = "NUVEM DE POLUICAO";
                break;
        }
        boss.vidaMax = boss.vida;
        inimigos.add(boss);
        bossAtivo = true;
        mensagens.add(new MsgFlutuante(px, py - 60, "BOSS: " + boss.bossNome + "!", new Color(255, 50, 50), 120));
    }

    // ======================= INIMIGOS =======================
    private void atualizarInimigos() {
        Iterator<Inimigo> it = inimigos.iterator();
        while (it.hasNext()) {
            Inimigo ini = it.next();
            float dx = px - ini.x; float dy = py - ini.y;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);

            // Comportamentos especiais por tipo
            float velMod = ini.velocidade;
            if (ini.tipo == 6) { // Sacola fantasma - movimento erratico
                ini.x += (float)Math.sin(contTempo * 0.05 + ini.y * 0.01) * 0.8f;
            }
            if (ini.tipo == 10) { // Oleo - deixa rastro (slow visual)
                if (contTempo % 30 == 0)
                    particulas.add(new Particula(ini.x + ini.tamanho/2f, ini.y + ini.tamanho/2f, new Color(40, 30, 20), 60));
            }

            if (dist > 1) {
                ini.x += (dx / dist) * velMod;
                ini.y += (dy / dist) * velMod;
            }
            if (ini.knockbackTimer > 0) {
                ini.x += ini.knockbackX; ini.y += ini.knockbackY; ini.knockbackTimer--;
            }

            // Dano ao jogador
            if (dist < (ini.tamanho / 2 + 18) && invencivel <= 0) {
                int danoReal = Math.max(1, ini.dano - armor);
                pVida -= danoReal;
                invencivel = 30;
                mensagens.add(new MsgFlutuante(px, py - 20, "-" + danoReal, new Color(255, 80, 80), 40));
                if (dist > 0) { px -= (dx / dist) * 15; py -= (dy / dist) * 15; }
                if (pVida <= 0) { pVida = 0; gameOver = true; }
            }

            // Morte
            if (ini.vida <= 0) {
                it.remove(); totalKills++;
                comboAtual++; comboTimer = 90;
                if (comboAtual > maxCombo) maxCombo = comboAtual;

                for (int i = 0; i < 12; i++)
                    particulas.add(new Particula(ini.x + ini.tamanho/2f, ini.y + ini.tamanho/2f, ini.getCor()));

                int xpAmt = ini.xpDrop;
                if (comboAtual >= 10) xpAmt = (int)(xpAmt * 1.5f);
                xpGems.add(new XPGem(ini.x + ini.tamanho/2f, ini.y + ini.tamanho/2f, xpAmt, ini.xpDrop >= 10));

                // Kill feed
                String nome = ini.isBoss ? ini.bossNome : nomeInimigos[Math.min(ini.tipo, nomeInimigos.length-1)];
                addKillFeed(nome);

                if (ini.isBoss) {
                    bossAtivo = false;
                    mensagens.add(new MsgFlutuante(ini.x, ini.y - 30, "BOSS DERROTADO!", new Color(255, 215, 0), 100));
                    for (int i = 0; i < 12; i++) {
                        float gx = ini.x + rand.nextFloat() * 80 - 40;
                        float gy = ini.y + rand.nextFloat() * 80 - 40;
                        xpGems.add(new XPGem(gx, gy, 15, true));
                    }
                }
            }
            if (ini.flashTimer > 0) ini.flashTimer--;
        }
    }

    private void addKillFeed(String nome) {
        killFeed.add(0, nome);
        killFeedTimer.add(0, 120);
        if (killFeed.size() > 5) { killFeed.remove(5); killFeedTimer.remove(5); }
    }

    // ======================= ARMAS =======================
    private void atualizarArmas() {
        if (armaNivel[0] > 0) {
            armaCooldown[0]--;
            if (armaCooldown[0] <= 0) { armaCooldown[0] = Math.max(12, armaCooldownMax[0] - armaNivel[0] * 5); dispararFolha(); }
        }
        if (armaNivel[1] > 0) {
            armaCooldown[1]--;
            if (armaCooldown[1] <= 0) { armaCooldown[1] = Math.max(35, armaCooldownMax[1] - armaNivel[1] * 10); ativarAura(); }
        }
        if (auraTimer > 0) auraTimer--;
        if (armaNivel[2] > 0) { orbitaAngulo += 0.06f + armaNivel[2] * 0.01f; verificarColisaoOrbita(); }
        if (armaNivel[3] > 0) {
            armaCooldown[3]--;
            if (armaCooldown[3] <= 0) { armaCooldown[3] = Math.max(50, armaCooldownMax[3] - armaNivel[3] * 10); ativarRaio(); }
        }
        if (raioTimer > 0) { raioTimer--; aplicarDanoRaio(); if (raioTimer <= 0) raioAnguloAtivo = -1; }
        if (armaNivel[4] > 0) {
            armaCooldown[4]--;
            if (armaCooldown[4] <= 0) { armaCooldown[4] = Math.max(25, armaCooldownMax[4] - armaNivel[4] * 8); lancarChuva(); }
        }
    }

    private void dispararFolha() {
        Inimigo alvo = encontrarMaisProximo();
        if (alvo == null) return;
        float dx = (alvo.x + alvo.tamanho/2f) - (px + pW/2f);
        float dy = (alvo.y + alvo.tamanho/2f) - (py + pH/2f);
        float dist = (float) Math.sqrt(dx*dx + dy*dy);
        if (dist < 1) return;
        float vel = 6.5f;
        int dano = 8 + armaNivel[0] * 4;
        int num = Math.min(armaNivel[0], 4);
        for (int i = 0; i < num; i++) {
            float spread = (i - (num-1)/2f) * 0.15f;
            float vx = (dx/dist)*vel + spread;
            float vy = (dy/dist)*vel + spread;
            projeteis.add(new Projetil(px+pW/2f, py+pH/2f, vx, vy, dano, 0, armaNivel[0] >= 5));
        }
    }

    private void ativarAura() {
        auraTimer = 15;
        float raio = 80 + armaNivel[1] * 22;
        int dano = 5 + armaNivel[1] * 3;
        for (Inimigo ini : inimigos) {
            float dx = (px+pW/2f)-(ini.x+ini.tamanho/2f);
            float dy = (py+pH/2f)-(ini.y+ini.tamanho/2f);
            if (Math.sqrt(dx*dx+dy*dy) < raio) aplicarDano(ini, dano);
        }
    }

    private void verificarColisaoOrbita() {
        int num = 2 + armaNivel[2]; float raio = 70 + armaNivel[2]*12; int dano = 10 + armaNivel[2]*5;
        for (int i = 0; i < num; i++) {
            float ang = orbitaAngulo + i*(float)(Math.PI*2/num);
            float gx = px+pW/2f+(float)Math.cos(ang)*raio;
            float gy = py+pH/2f+(float)Math.sin(ang)*raio;
            for (Inimigo ini : inimigos) {
                float dx = gx-(ini.x+ini.tamanho/2f); float dy = gy-(ini.y+ini.tamanho/2f);
                if (Math.sqrt(dx*dx+dy*dy) < ini.tamanho/2f+12 && ini.orbitaHitCooldown <= 0) {
                    aplicarDano(ini, dano); ini.orbitaHitCooldown = 20;
                }
            }
        }
        for (Inimigo ini : inimigos) if (ini.orbitaHitCooldown > 0) ini.orbitaHitCooldown--;
    }

    private void ativarRaio() {
        Inimigo alvo = encontrarMaisProximo();
        if (alvo == null) return;
        raioAnguloAtivo = (float)Math.atan2((alvo.y+alvo.tamanho/2f)-(py+pH/2f),(alvo.x+alvo.tamanho/2f)-(px+pW/2f));
        raioTimer = 20 + armaNivel[3]*5;
    }

    private void aplicarDanoRaio() {
        if (raioAnguloAtivo < 0) return;
        int dano = 3 + armaNivel[3]*2;
        float len = 450 + armaNivel[3]*60;
        float cx = px+pW/2f, cy = py+pH/2f;
        float ex = cx+(float)Math.cos(raioAnguloAtivo)*len;
        float ey = cy+(float)Math.sin(raioAnguloAtivo)*len;
        for (Inimigo ini : inimigos) {
            float ix = ini.x+ini.tamanho/2f, iy = ini.y+ini.tamanho/2f;
            if (distPontoSeg(ix,iy,cx,cy,ex,ey) < ini.tamanho/2f+10) aplicarDano(ini, dano);
        }
    }

    private float distPontoSeg(float px2,float py2,float ax,float ay,float bx,float by) {
        float abx=bx-ax,aby=by-ay,apx=px2-ax,apy=py2-ay;
        float t=(apx*abx+apy*aby)/(abx*abx+aby*aby+0.001f);
        t=Math.max(0,Math.min(1,t));
        float cx2=ax+t*abx,cy2=ay+t*aby;
        return (float)Math.sqrt((px2-cx2)*(px2-cx2)+(py2-cy2)*(py2-cy2));
    }

    private void lancarChuva() {
        int num = 3 + armaNivel[4]; int dano = 12 + armaNivel[4]*5;
        for (int i = 0; i < num; i++) {
            float rx = px + rand.nextFloat()*500-250;
            float ry = py + rand.nextFloat()*500-250;
            projeteis.add(new Projetil(rx, ry-350, 0, 7.5f, dano, 1, false));
        }
    }

    private void aplicarDano(Inimigo ini, int dano) {
        ini.vida -= dano; ini.flashTimer = 6; danoTotal += dano;
        float dx = ini.x-px, dy = ini.y-py;
        float dist = (float)Math.sqrt(dx*dx+dy*dy)+0.1f;
        ini.knockbackX = (dx/dist)*3.5f; ini.knockbackY = (dy/dist)*3.5f; ini.knockbackTimer = 4;
    }

    private Inimigo encontrarMaisProximo() {
        Inimigo mais = null; float menor = Float.MAX_VALUE;
        for (Inimigo ini : inimigos) {
            float dx=px-ini.x, dy=py-ini.y; float d=dx*dx+dy*dy;
            if (d < menor) { menor=d; mais=ini; }
        }
        return mais;
    }

    // ======================= PROJETEIS =======================
    private void atualizarProjeteis() {
        Iterator<Projetil> it = projeteis.iterator();
        while (it.hasNext()) {
            Projetil p = it.next(); p.x += p.vx; p.y += p.vy; p.vida--;
            boolean rem = false;
            for (Inimigo ini : inimigos) {
                float dx=p.x-(ini.x+ini.tamanho/2f),dy=p.y-(ini.y+ini.tamanho/2f);
                if (Math.sqrt(dx*dx+dy*dy) < ini.tamanho/2f+8) {
                    aplicarDano(ini, p.dano);
                    if (!p.perfura) { rem = true; break; }
                }
            }
            if (rem || p.vida <= 0) {
                it.remove();
                particulas.add(new Particula(p.x, p.y, p.tipo==0?new Color(50,200,50):new Color(100,180,255)));
            }
        }
    }

    // ======================= XP GEMS =======================
    private void atualizarXPGems() {
        Iterator<XPGem> it = xpGems.iterator();
        while (it.hasNext()) {
            XPGem g = it.next();
            float dx=(px+pW/2f)-g.x, dy=(py+pH/2f)-g.y;
            float dist=(float)Math.sqrt(dx*dx+dy*dy);
            float raioAtr = 110 + nivelJogador*6;
            if (dist < raioAtr) { g.x += (dx/dist)*5; g.y += (dy/dist)*5; }
            if (dist < 25) {
                it.remove(); xpAtual += g.valor;
                if (xpAtual >= xpProxNivel) subirNivel();
            }
            g.timer++;
        }
    }

    private void subirNivel() {
        xpAtual -= xpProxNivel;
        xpProxNivel = (int)(xpProxNivel * 1.25f) + 8;
        nivelJogador++;
        pVidaMax += 5; pVida = Math.min(pVida + 25, pVidaMax);
        pVelBase += 0.04f;
        if (nivelJogador % 3 == 0) armor++;
        escolhendoUpgrade = true;
        gerarOpcoesUpgrade();
        mensagens.add(new MsgFlutuante(px, py - 50, "NIVEL " + nivelJogador + "!", new Color(255, 215, 0), 80));
    }

    private void gerarOpcoesUpgrade() {
        ArrayList<Integer> d = new ArrayList<>();
        for (int i = 0; i < 5; i++) if (armaNivel[i] < 8) d.add(i);
        d.add(5); d.add(6); d.add(7); d.add(8);
        Collections.shuffle(d, rand);
        for (int i = 0; i < 3; i++) opcoesUpgrade[i] = d.get(i % d.size());
        upgradeSelecionado = 0;
    }

    private void aplicarUpgrade(int op) {
        if (op < 5) armaNivel[op]++;
        else if (op == 5) { pVidaMax += 25; pVida = Math.min(pVida+25, pVidaMax); }
        else if (op == 6) pVelBase += 0.4f;
        else if (op == 7) { pVida = pVidaMax; }
        else if (op == 8) { armor += 2; }
        escolhendoUpgrade = false;
    }

    private void atualizarParticulas() {
        Iterator<Particula> it = particulas.iterator();
        while (it.hasNext()) { Particula p = it.next(); p.atualizar(); if (p.vida <= 0) it.remove(); }
        Iterator<MsgFlutuante> mit = mensagens.iterator();
        while (mit.hasNext()) { MsgFlutuante m = mit.next(); m.atualizar(); if (m.vida <= 0) mit.remove(); }
    }

    // ======================= RENDERIZACAO =======================
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (!jogoIniciado) { desenharTelaInicial(g2); return; }

        g2.translate(-camX, -camY);
        desenharCidade(g2);
        desenharXPGems(g2);
        desenharInimigos(g2);
        desenharEfeitosArmas(g2);
        desenharProjeteis(g2);
        desenharJogador(g2);
        desenharParticulas(g2);
        desenharMensagens(g2);
        g2.translate(camX, camY);

        desenharHUD(g2);
        desenharMinimapa(g2);
        desenharKillFeed(g2);
        desenharBarraArmas(g2);

        if (jogoPausado) desenharPausa(g2);
        if (escolhendoUpgrade) desenharMenuUpgrade(g2);
        if (gameOver) desenharGameOver(g2);
        if (entreWaves && !escolhendoUpgrade) desenharEntreWaves(g2);
    }

    // ======================= MAPA =======================
    private void desenharCidade(Graphics2D g2) {
        int vx1=(int)camX-120, vy1=(int)camY-120;
        int vx2=(int)camX+TELA_W+120, vy2=(int)camY+TELA_H+120;

        // Asfalto
        g2.setColor(new Color(55, 55, 58));
        g2.fillRect(vx1, vy1, TELA_W+240, TELA_H+240);

        // Ruas grid
        g2.setColor(new Color(68, 68, 72));
        for (int x = 0; x < MAPA_W; x += 250) {
            if (x+55 > vx1 && x < vx2) g2.fillRect(x, Math.max(0,vy1), 55, Math.min(MAPA_H,vy2)-Math.max(0,vy1));
        }
        for (int y = 0; y < MAPA_H; y += 250) {
            if (y+55 > vy1 && y < vy2) g2.fillRect(Math.max(0,vx1), y, Math.min(MAPA_W,vx2)-Math.max(0,vx1), 55);
        }

        // Faixas centrais tracejadas
        g2.setColor(new Color(200, 180, 50, 140));
        for (int x = 0; x < MAPA_W; x += 250) {
            if (x+28 < vx1 || x+28 > vx2) continue;
            for (int dy = Math.max(0,vy1); dy < Math.min(MAPA_H,vy2); dy += 28) g2.fillRect(x+26, dy, 3, 14);
        }
        for (int y = 0; y < MAPA_H; y += 250) {
            if (y+28 < vy1 || y+28 > vy2) continue;
            for (int dx = Math.max(0,vx1); dx < Math.min(MAPA_W,vx2); dx += 28) g2.fillRect(dx, y+26, 14, 3);
        }

        // Calcadas
        g2.setColor(new Color(155, 150, 140));
        for (int x = 55; x < MAPA_W; x += 250) {
            if (x < vx2 && x+10 > vx1) {
                g2.fillRect(x, Math.max(0,vy1), 10, Math.min(MAPA_H,vy2)-Math.max(0,vy1));
                g2.fillRect(x+185, Math.max(0,vy1), 10, Math.min(MAPA_H,vy2)-Math.max(0,vy1));
            }
        }
        for (int y = 55; y < MAPA_H; y += 250) {
            if (y < vy2 && y+10 > vy1) {
                g2.fillRect(Math.max(0,vx1), y, Math.min(MAPA_W,vx2)-Math.max(0,vx1), 10);
                g2.fillRect(Math.max(0,vx1), y+185, Math.min(MAPA_W,vx2)-Math.max(0,vx1), 10);
            }
        }

        // Faixas de pedestres
        g2.setColor(new Color(230, 230, 220, 160));
        for (int[] fp : faixasPedestre) {
            if (fp[0]+50<vx1||fp[0]>vx2||fp[1]+50<vy1||fp[1]>vy2) continue;
            for (int s = 0; s < 50; s += 10) {
                g2.fillRect(fp[0]+s, fp[1]+50, 6, 3);
                g2.fillRect(fp[0]+50, fp[1]+s, 3, 6);
            }
        }

        // Parques
        for (int[] p : parques) {
            if (p[0]+p[2]<vx1||p[0]>vx2||p[1]+p[3]<vy1||p[1]>vy2) continue;
            g2.setColor(new Color(50, 130, 40, 180));
            g2.fillRoundRect(p[0], p[1], p[2], p[3], 20, 20);
            g2.setColor(new Color(70, 150, 55, 100));
            g2.fillRoundRect(p[0]+8, p[1]+8, p[2]-16, p[3]-16, 15, 15);
            // Mini arvores no parque
            g2.setColor(new Color(34, 100, 34));
            for (int i = 0; i < 3; i++) {
                int tx = p[0]+15+i*(p[2]/4);
                int ty = p[1]+p[3]/2-10;
                g2.fillOval(tx, ty, 18, 14);
                g2.setColor(new Color(101,67,33));
                g2.fillRect(tx+7, ty+12, 4, 8);
                g2.setColor(new Color(34, 100, 34));
            }
        }

        // Predios
        for (int[] p : predios) {
            if (p[0]+p[2]<vx1||p[0]>vx2||p[1]+p[3]<vy1||p[1]>vy2) continue;
            desenharPredio(g2, p[0], p[1], p[2], p[3], p[4]);
        }

        // Carros
        for (int[] c : carros) {
            if (c[0]<vx1-50||c[0]>vx2||c[1]<vy1-30||c[1]>vy2) continue;
            desenharCarro(g2, c[0], c[1], c[2]);
        }

        // Bueiros
        g2.setColor(new Color(35, 35, 35));
        for (int[] b : bueiros) {
            if (b[0]<vx1-10||b[0]>vx2||b[1]<vy1-10||b[1]>vy2) continue;
            g2.fillOval(b[0], b[1], 16, 16);
            g2.setColor(new Color(50, 50, 50));
            g2.drawLine(b[0]+3, b[1]+5, b[0]+13, b[1]+5);
            g2.drawLine(b[0]+3, b[1]+8, b[0]+13, b[1]+8);
            g2.drawLine(b[0]+3, b[1]+11, b[0]+13, b[1]+11);
            g2.setColor(new Color(35, 35, 35));
        }

        // Lixeiras
        for (int[] l : lixeiras) {
            if (l[0]<vx1-10||l[0]>vx2||l[1]<vy1-20||l[1]>vy2) continue;
            Color[] cl = {new Color(60,130,60), new Color(60,60,180), new Color(180,180,50)};
            g2.setColor(cl[l[2]]);
            g2.fillRoundRect(l[0], l[1], 12, 16, 3, 3);
            g2.setColor(cl[l[2]].darker());
            g2.fillRect(l[0]-1, l[1], 14, 3);
        }

        // Hidrantes
        for (int[] h : hidrantes) {
            if (h[0]<vx1-10||h[0]>vx2||h[1]<vy1-15||h[1]>vy2) continue;
            g2.setColor(new Color(200, 50, 50));
            g2.fillRoundRect(h[0], h[1], 10, 16, 3, 3);
            g2.setColor(new Color(180, 40, 40));
            g2.fillRect(h[0]-2, h[1]+4, 14, 3);
            g2.fillRect(h[0]+3, h[1]-2, 4, 4);
        }

        // Arvores urbanas
        for (int[] a : arvoresUrbanas) {
            if (a[0]<vx1-20||a[0]>vx2||a[1]<vy1-25||a[1]>vy2) continue;
            g2.setColor(new Color(101,67,33));
            g2.fillRect(a[0]+6, a[1]+14, 5, 12);
            int[] verdes = {34,44,54};
            g2.setColor(new Color(verdes[a[2]],100+a[2]*20,verdes[a[2]]));
            g2.fillOval(a[0], a[1], 18, 16);
        }

        // Postes
        for (int[] p : postes) {
            if (p[0]<vx1-15||p[0]>vx2||p[1]<vy1-40||p[1]>vy2) continue;
            g2.setColor(new Color(90, 90, 90));
            g2.fillRect(p[0], p[1], 4, 38);
            g2.setColor(new Color(130, 130, 120));
            g2.fillRect(p[0]-6, p[1], 16, 4);
            g2.setColor(new Color(255, 250, 200, 30));
            g2.fillOval(p[0]-18, p[1]+32, 40, 25);
        }

        // Semaforos
        for (int[] s : semaforos) {
            if (s[0]<vx1-10||s[0]>vx2||s[1]<vy1-30||s[1]>vy2) continue;
            g2.setColor(new Color(60,60,60));
            g2.fillRect(s[0]+2, s[1]+15, 3, 18);
            g2.fillRoundRect(s[0], s[1], 8, 16, 3, 3);
            Color[] luzes = {new Color(255,50,50),new Color(255,200,50),new Color(50,200,50)};
            for (int i=0; i<3; i++) {
                g2.setColor(i==s[2]? luzes[i] : luzes[i].darker().darker().darker());
                g2.fillOval(s[0]+1, s[1]+1+i*5, 5, 5);
            }
        }

        // Bancos
        for (int[] b : bancos) {
            if (b[0]<vx1-15||b[0]>vx2||b[1]<vy1-10||b[1]>vy2) continue;
            g2.setColor(new Color(101,67,33));
            g2.fillRect(b[0], b[1]+6, 22, 3);
            g2.fillRect(b[0], b[1], 22, 3);
            g2.setColor(new Color(70,70,70));
            g2.fillRect(b[0]+2, b[1]+3, 3, 6);
            g2.fillRect(b[0]+17, b[1]+3, 3, 6);
        }

        // Placas
        for (int[] p : placas) {
            if (p[0]<vx1-10||p[0]>vx2||p[1]<vy1-25||p[1]>vy2) continue;
            g2.setColor(new Color(80,80,80));
            g2.fillRect(p[0]+4, p[1]+10, 3, 16);
            Color[] cp = {new Color(50,100,180),new Color(50,150,50),new Color(200,180,50),new Color(180,50,50)};
            g2.setColor(cp[p[2]]);
            g2.fillRoundRect(p[0], p[1], 12, 10, 2, 2);
        }

        // Borda
        g2.setColor(new Color(80,80,80));
        g2.setStroke(new BasicStroke(8));
        g2.drawRect(4, 4, MAPA_W-8, MAPA_H-8);
        g2.setStroke(new BasicStroke(1));
    }

    private void desenharPredio(Graphics2D g2, int x, int y, int w, int h, int tipo) {
        Color[] cores = {
            new Color(115,108,102), new Color(135,125,115), new Color(95,110,125),
            new Color(125,115,108), new Color(140,120,100), new Color(100,100,115)
        };
        // Sombra
        g2.setColor(new Color(0,0,0,30));
        g2.fillRect(x+4, y+4, w, h);
        // Corpo
        g2.setColor(cores[tipo]);
        g2.fillRect(x, y, w, h);
        g2.setColor(cores[tipo].darker());
        g2.drawRect(x, y, w, h);
        // Topo
        g2.setColor(cores[tipo].darker().darker());
        g2.fillRect(x, y, w, 5);
        // Janelas com brilho alternado
        for (int jx = x+8; jx < x+w-10; jx += 16) {
            for (int jy = y+10; jy < y+h-10; jy += 16) {
                boolean acesa = ((jx+jy) % 32 < 16);
                g2.setColor(acesa ? new Color(200,220,245,200) : new Color(120,140,160,120));
                g2.fillRect(jx, jy, 10, 10);
                g2.setColor(new Color(80,80,80,80));
                g2.drawLine(jx+5, jy, jx+5, jy+10);
                g2.drawLine(jx, jy+5, jx+10, jy+5);
            }
        }
        // Porta no andar terreo
        if (h > 30) {
            g2.setColor(new Color(70,50,30));
            g2.fillRect(x+w/2-5, y+h-14, 10, 14);
            g2.setColor(new Color(200,180,50));
            g2.fillOval(x+w/2+2, y+h-8, 2, 2);
        }
    }

    private void desenharCarro(Graphics2D g2, int x, int y, int cor) {
        Color[] cc = {
            new Color(180,40,40), new Color(40,80,180), new Color(215,215,215),
            new Color(45,45,45), new Color(200,180,50), new Color(50,150,50)
        };
        g2.setColor(new Color(0,0,0,25));
        g2.fillRoundRect(x+2, y+8, 42, 20, 5, 5);
        g2.setColor(cc[cor]);
        g2.fillRoundRect(x, y+6, 42, 18, 6, 6);
        g2.setColor(cc[cor].darker());
        g2.fillRoundRect(x+8, y, 26, 14, 5, 5);
        g2.setColor(new Color(140,190,220));
        g2.fillRect(x+10, y+2, 10, 9);
        g2.fillRect(x+22, y+2, 10, 9);
        g2.setColor(new Color(255,255,200,150));
        g2.fillOval(x+38, y+10, 5, 5);
        g2.setColor(new Color(255,50,50,150));
        g2.fillOval(x-1, y+10, 5, 5);
        g2.setColor(new Color(25,25,25));
        g2.fillOval(x+5, y+20, 10, 10);
        g2.fillOval(x+27, y+20, 10, 10);
        g2.setColor(new Color(60,60,60));
        g2.fillOval(x+7, y+22, 6, 6);
        g2.fillOval(x+29, y+22, 6, 6);
    }

    private void desenharXPGems(Graphics2D g2) {
        for (XPGem gem : xpGems) {
            int pulse = (int)(Math.sin(gem.timer*0.15)*2);
            int s = (gem.grande?12:8) + pulse;
            if (gem.grande) {
                g2.setColor(new Color(100,255,100,220));
                g2.fillOval((int)gem.x-s/2,(int)gem.y-s/2,s,s);
                g2.setColor(new Color(200,255,200,100));
                g2.fillOval((int)gem.x-s/2+1,(int)gem.y-s/2+1,s/2,s/2);
            } else {
                g2.setColor(new Color(50,200,255,220));
                g2.fillOval((int)gem.x-s/2,(int)gem.y-s/2,s,s);
                g2.setColor(new Color(180,230,255,120));
                g2.fillOval((int)gem.x-2,(int)gem.y-2,3,3);
            }
        }
    }

    // ======================= INIMIGOS RENDER =======================
    private void desenharInimigos(Graphics2D g2) {
        for (Inimigo ini : inimigos) {
            if (ini.x+ini.tamanho<camX-50||ini.x>camX+TELA_W+50||ini.y+ini.tamanho<camY-50||ini.y>camY+TELA_H+50) continue;
            int x=(int)ini.x, y=(int)ini.y, t=ini.tamanho;
            g2.setColor(new Color(0,0,0,35));
            g2.fillOval(x+3, y+t-5, t-6, 7);
            if (ini.flashTimer > 0) { g2.setColor(Color.WHITE); g2.fillOval(x,y,t,t); }
            else desenharInimigoTipo(g2, ini);
            if (ini.isBoss || ini.vida < ini.vidaMax) {
                int bw = Math.max(t, 40);
                g2.setColor(new Color(0,0,0,140));
                g2.fillRoundRect(x-(bw-t)/2, y-10, bw, 6, 3, 3);
                float pct = (float)ini.vida/ini.vidaMax;
                Color hc = pct>0.5f?new Color(70,200,70):pct>0.25f?new Color(220,180,50):new Color(220,50,50);
                g2.setColor(hc);
                g2.fillRoundRect(x-(bw-t)/2, y-10, (int)(bw*pct), 6, 3, 3);
            }
            if (ini.isBoss) {
                g2.setFont(new Font("Arial",Font.BOLD,12));
                g2.setColor(new Color(255,60,60));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(ini.bossNome, x+t/2-fm.stringWidth(ini.bossNome)/2, y-14);
            }
        }
    }

    private void desenharInimigoTipo(Graphics2D g2, Inimigo ini) {
        int x=(int)ini.x, y=(int)ini.y, t=ini.tamanho;
        if (ini.isBoss) { desenharBoss(g2, ini); return; }
        switch (ini.tipo) {
            case 0: // Saco de lixo
                g2.setColor(new Color(45,45,45)); g2.fillOval(x+2,y+4,t-4,t-4);
                g2.setColor(new Color(65,65,65)); g2.fillRect(x+t/2-4,y,8,8);
                g2.setColor(new Color(200,200,50)); g2.fillOval(x+t/3-2,y+t/3,5,5); g2.fillOval(x+2*t/3-3,y+t/3,5,5);
                g2.setColor(new Color(150,150,50)); g2.drawArc(x+t/3,y+t/2,t/3,4,0,-180);
                break;
            case 1: // Lata amassada
                g2.setColor(new Color(180,55,55)); g2.fillRoundRect(x+3,y+3,t-6,t-6,6,6);
                g2.setColor(new Color(210,210,210)); g2.fillRect(x+3,y+3,t-6,4); g2.fillRect(x+3,y+t-7,t-6,4);
                g2.setColor(new Color(255,100,100)); g2.fillOval(x+t/3-2,y+t/3+2,5,5); g2.fillOval(x+2*t/3-3,y+t/3+2,5,5);
                break;
            case 2: // Garrafa toxica
                g2.setColor(new Color(70,170,70)); g2.fillRoundRect(x+5,y+2,t-10,t-4,8,8);
                g2.setColor(new Color(50,130,50)); g2.fillRect(x+t/2-3,y-2,6,6);
                g2.setColor(new Color(255,200,50)); g2.fillOval(x+t/3,y+t/3,4,4); g2.fillOval(x+2*t/3-4,y+t/3,4,4);
                g2.setColor(new Color(100,200,50,100)); g2.fillOval(x+2,y+t-8,8,6);
                break;
            case 3: // Pneu rolante
                g2.setColor(new Color(35,35,35)); g2.fillOval(x+1,y+1,t-2,t-2);
                g2.setColor(new Color(55,55,58)); g2.fillOval(x+t/4,y+t/4,t/2,t/2);
                g2.setColor(new Color(35,35,35)); g2.fillOval(x+t/3,y+t/3,t/3,t/3);
                g2.setColor(new Color(255,50,50)); g2.fillOval(x+t/3,y+t/4,5,5); g2.fillOval(x+2*t/3-5,y+t/4,5,5);
                break;
            case 4: // Bateria venenosa
                g2.setColor(new Color(35,35,35)); g2.fillRoundRect(x+4,y+4,t-8,t-8,4,4);
                g2.setColor(new Color(200,175,0)); g2.fillRect(x+t/2-4,y,8,5);
                g2.setColor(new Color(200,50,200)); g2.fillOval(x+t/3-2,y+t/3,6,6); g2.fillOval(x+2*t/3-4,y+t/3,6,6);
                g2.setColor(new Color(255,255,0,120)); g2.drawLine(x+2,y+t/2,x-4,y+t/2+5); g2.drawLine(x+t-2,y+t/2,x+t+4,y+t/2-5);
                break;
            case 5: // Gosma de esgoto
                g2.setColor(new Color(90,140,45)); g2.fillOval(x,y+2,t,t-2);
                g2.setColor(new Color(70,110,35)); g2.fillOval(x+4,y+6,t-8,t-10);
                g2.setColor(new Color(255,255,100)); g2.fillOval(x+t/3-2,y+t/3-2,6,6); g2.fillOval(x+2*t/3-4,y+t/3-2,6,6);
                g2.setColor(new Color(110,170,55,120)); g2.fillOval(x-4,y+t-9,9,7); g2.fillOval(x+t-6,y+t-7,8,6);
                break;
            case 6: // Sacola fantasma
                int ghostAlpha = 140 + (int)(Math.sin(contTempo*0.08+ini.x)*40);
                g2.setColor(new Color(210,210,220,ghostAlpha));
                g2.fillOval(x+3,y+5,t-6,t-6);
                g2.setColor(new Color(190,190,200,ghostAlpha-30));
                g2.fillArc(x+6,y+1,7,10,0,180); g2.fillArc(x+t-13,y+1,7,10,0,180);
                g2.setColor(new Color(50,50,60,ghostAlpha));
                g2.fillOval(x+t/3,y+t/3,5,6); g2.fillOval(x+2*t/3-5,y+t/3,5,6);
                // Ondulacao na base
                for (int i=0; i<3; i++) {
                    int ox = x+4+i*((t-8)/3);
                    int oy = y+t-6+(int)(Math.sin(contTempo*0.1+i)*3);
                    g2.setColor(new Color(210,210,220,ghostAlpha-50));
                    g2.fillOval(ox, oy, (t-8)/3, 6);
                }
                break;
            case 7: // Copo quebrado
                g2.setColor(new Color(220,220,230,190));
                int[] xp = {x+5,x+8,x+t-8,x+t-5};
                int[] yp = {y+2,y+t-4,y+t-4,y+2};
                g2.fillPolygon(xp,yp,4);
                g2.setColor(new Color(180,50,50,150));
                g2.drawLine(x+t/2,y+4,x+t/2-3,y+t/2);
                g2.drawLine(x+t/2-3,y+t/2,x+t/2+2,y+t-6);
                g2.setColor(new Color(255,150,50)); g2.fillOval(x+t/3,y+t/3,4,4); g2.fillOval(x+2*t/3-4,y+t/3,4,4);
                break;
            case 8: // Papel cortante
                g2.setColor(new Color(235,225,195));
                AffineTransform old = g2.getTransform();
                g2.rotate(Math.sin(contTempo*0.05)*0.3, x+t/2, y+t/2);
                g2.fillRect(x+3,y+3,t-6,t-6);
                g2.setColor(new Color(180,170,145)); g2.drawRect(x+3,y+3,t-6,t-6);
                for (int i=0;i<4;i++) g2.drawLine(x+6,y+7+i*5,x+t-6,y+7+i*5);
                g2.setTransform(old);
                g2.setColor(new Color(200,50,50)); g2.fillOval(x+t/3,y+t/3,4,4); g2.fillOval(x+2*t/3-4,y+t/3,4,4);
                break;
            case 9: // Pilha radioativa
                g2.setColor(new Color(50,50,50)); g2.fillRoundRect(x+t/4,y+2,t/2,t-4,4,4);
                g2.setColor(new Color(255,200,0)); g2.fillRect(x+t/4,y+t/3,t/2,t/4);
                g2.setColor(new Color(0,255,0,100+(int)(Math.sin(contTempo*0.1)*50)));
                g2.fillOval(x,y,t,t);
                g2.setColor(new Color(255,50,50)); g2.fillOval(x+t/3,y+t/4,4,4); g2.fillOval(x+2*t/3-4,y+t/4,4,4);
                break;
            case 10: // Oleo escorregadio
                g2.setColor(new Color(30,25,15)); g2.fillOval(x+1,y+3,t-2,t-4);
                g2.setColor(new Color(50,40,20,180)); g2.fillOval(x+4,y+6,t-8,t-10);
                g2.setColor(new Color(80,70,40,100));
                g2.fillOval(x-5,y+t-6,t+10,6);
                g2.setColor(new Color(200,180,50)); g2.fillOval(x+t/3,y+t/3,5,5); g2.fillOval(x+2*t/3-5,y+t/3,5,5);
                break;
            case 11: // Entulho pesado
                g2.setColor(new Color(130,120,100)); g2.fillRect(x+2,y+t/4,t-4,t*3/4);
                g2.setColor(new Color(110,100,80)); g2.fillRect(x+4,y+2,t/2,t/3);
                g2.setColor(new Color(90,80,65)); g2.fillRect(x+t/3,y+t/4+2,t/3,t/4);
                g2.setColor(new Color(180,50,50)); g2.fillOval(x+t/3-2,y+t/4-2,6,6); g2.fillOval(x+2*t/3-4,y+t/4-2,6,6);
                break;
            default:
                g2.setColor(new Color(100,80,60)); g2.fillOval(x,y,t,t);
                break;
        }
    }

    private void desenharBoss(Graphics2D g2, Inimigo ini) {
        int x=(int)ini.x, y=(int)ini.y, t=ini.tamanho;
        int bossType = ini.tipo % 3;
        switch (bossType) {
            case 0: // Lixao Toxico
                g2.setColor(new Color(70,90,35)); g2.fillOval(x,y+5,t,t-5);
                g2.setColor(new Color(55,75,25)); g2.fillOval(x+5,y,t-10,t-10);
                g2.setColor(new Color(255,50,50)); g2.fillOval(x+t/3-6,y+t/3,12,12); g2.fillOval(x+2*t/3-6,y+t/3,12,12);
                g2.setColor(new Color(0,0,0)); g2.fillOval(x+t/3-2,y+t/3+3,5,5); g2.fillOval(x+2*t/3-2,y+t/3+3,5,5);
                g2.setColor(new Color(100,200,50,130)); g2.fillOval(x+3,y+t-16,14,12); g2.fillOval(x+t-18,y+t-14,12,10);
                g2.setColor(new Color(150,50,50)); g2.drawArc(x+t/4,y+t/2+5,t/2,12,0,-180);
                break;
            case 1: // Caminhao de Lixo
                g2.setColor(new Color(100,100,90)); g2.fillRoundRect(x,y+t/4,t,t*3/4,8,8);
                g2.setColor(new Color(80,80,70)); g2.fillRect(x+t-20,y,20,t/3+5);
                g2.setColor(new Color(140,190,220)); g2.fillRect(x+t-18,y+3,7,10); g2.fillRect(x+t-9,y+3,7,10);
                g2.setColor(new Color(30,30,30)); g2.fillOval(x+5,y+t-12,14,14); g2.fillOval(x+t-20,y+t-12,14,14);
                g2.setColor(new Color(255,50,50)); g2.fillOval(x+t/3,y+t/3,8,8); g2.fillOval(x+2*t/3-8,y+t/3,8,8);
                break;
            case 2: // Nuvem de Poluicao
                int a = 130+(int)(Math.sin(contTempo*0.05)*30);
                g2.setColor(new Color(80,70,60,a));
                g2.fillOval(x,y+t/4,t,t/2);
                g2.fillOval(x+t/6,y,t*2/3,t/2);
                g2.fillOval(x+t/4,y+t/3,t/2,t/2);
                g2.setColor(new Color(255,80,80,a+30)); g2.fillOval(x+t/3,y+t/3,8,8); g2.fillOval(x+2*t/3-8,y+t/3,8,8);
                g2.setColor(new Color(60,50,40,a-30));
                g2.fillOval(x-8,y+t/2,20,12);
                g2.fillOval(x+t-12,y+t/2,20,12);
                break;
        }
    }

    private void desenharEfeitosArmas(Graphics2D g2) {
        if (armaNivel[1] > 0 && auraTimer > 0) {
            float raio = 80+armaNivel[1]*22;
            int a = Math.min(80, auraTimer*6);
            g2.setColor(new Color(50,255,50,a));
            g2.fillOval((int)(px+pW/2-raio),(int)(py+pH/2-raio),(int)(raio*2),(int)(raio*2));
            g2.setColor(new Color(100,255,100,a+20));
            g2.setStroke(new BasicStroke(2)); g2.drawOval((int)(px+pW/2-raio),(int)(py+pH/2-raio),(int)(raio*2),(int)(raio*2));
            g2.setStroke(new BasicStroke(1));
        }
        if (armaNivel[2] > 0) {
            int num=2+armaNivel[2]; float raio=70+armaNivel[2]*12;
            for (int i=0;i<num;i++) {
                float ang=orbitaAngulo+i*(float)(Math.PI*2/num);
                float gx=px+pW/2f+(float)Math.cos(ang)*raio;
                float gy=py+pH/2f+(float)Math.sin(ang)*raio;
                g2.setColor(new Color(100,200,255,200));
                g2.fillRoundRect((int)gx-5,(int)gy-8,10,16,4,4);
                g2.setColor(new Color(70,170,230)); g2.fillRect((int)gx-3,(int)gy-10,6,4);
                g2.setColor(new Color(200,240,255,100)); g2.fillRect((int)gx-3,(int)gy-5,2,8);
            }
        }
        if (raioAnguloAtivo >= 0 && raioTimer > 0) {
            float len=450+armaNivel[3]*60;
            float cx=px+pW/2f,cy=py+pH/2f;
            float ex=cx+(float)Math.cos(raioAnguloAtivo)*len;
            float ey=cy+(float)Math.sin(raioAnguloAtivo)*len;
            int a=Math.min(200,raioTimer*12);
            g2.setColor(new Color(50,255,50,a));
            g2.setStroke(new BasicStroke(6+armaNivel[3])); g2.drawLine((int)cx,(int)cy,(int)ex,(int)ey);
            g2.setColor(new Color(200,255,200,a/2));
            g2.setStroke(new BasicStroke(14+armaNivel[3]*2)); g2.drawLine((int)cx,(int)cy,(int)ex,(int)ey);
            g2.setStroke(new BasicStroke(1));
        }
    }

    private void desenharProjeteis(Graphics2D g2) {
        for (Projetil p : projeteis) {
            if (p.tipo == 0) {
                g2.setColor(new Color(50,200,50));
                AffineTransform old = g2.getTransform();
                g2.rotate(Math.atan2(p.vy,p.vx),p.x,p.y);
                g2.fillOval((int)p.x-7,(int)p.y-3,14,6);
                g2.setColor(new Color(30,150,30)); g2.drawLine((int)p.x-5,(int)p.y,(int)p.x+5,(int)p.y);
                g2.setTransform(old);
            } else {
                g2.setColor(new Color(100,180,255,200)); g2.fillOval((int)p.x-5,(int)p.y-5,10,10);
                g2.setColor(new Color(150,220,255,100)); g2.fillOval((int)p.x-2,(int)p.y-7,4,4);
            }
        }
    }

    private void desenharJogador(Graphics2D g2) {
        int x=(int)px, y=(int)py;
        int oY = (frameAnim==1||frameAnim==3)?-2:0;
        if (invencivel > 0 && invencivel%4<2) return;
        g2.setColor(new Color(0,0,0,50)); g2.fillOval(x+4,y+44,28,8);
        g2.setColor(new Color(50,80,160));
        if (frameAnim==0||frameAnim==2) { g2.fillRoundRect(x+10,y+32+oY,7,14,3,3); g2.fillRoundRect(x+19,y+32+oY,7,14,3,3); }
        else if (frameAnim==1) { g2.fillRoundRect(x+8,y+32+oY,7,14,3,3); g2.fillRoundRect(x+21,y+30+oY,7,14,3,3); }
        else { g2.fillRoundRect(x+21,y+32+oY,7,14,3,3); g2.fillRoundRect(x+8,y+30+oY,7,14,3,3); }
        g2.setColor(new Color(30,150,30)); g2.fillRoundRect(x+8,y+16+oY,20,18,6,6);
        g2.setColor(new Color(200,255,200)); g2.fillOval(x+15,y+22+oY,6,6);
        g2.setColor(new Color(30,150,30)); g2.fillOval(x+16,y+23+oY,4,4);
        g2.setColor(new Color(240,200,160));
        if (frameAnim==1) { g2.fillRoundRect(x+4,y+18+oY,6,12,3,3); g2.fillRoundRect(x+26,y+16+oY,6,12,3,3); }
        else if (frameAnim==3) { g2.fillRoundRect(x+4,y+16+oY,6,12,3,3); g2.fillRoundRect(x+26,y+18+oY,6,12,3,3); }
        else { g2.fillRoundRect(x+4,y+17+oY,6,12,3,3); g2.fillRoundRect(x+26,y+17+oY,6,12,3,3); }
        g2.setColor(new Color(240,200,160)); g2.fillOval(x+9,y+2+oY,18,18);
        g2.setColor(new Color(80,50,30)); g2.fillArc(x+9,y+oY,18,14,0,180);
        g2.setColor(Color.WHITE);
        if (indoEsquerda) { g2.fillOval(x+11,y+9+oY,6,5); g2.fillOval(x+18,y+9+oY,6,5); g2.setColor(new Color(50,50,50)); g2.fillOval(x+12,y+10+oY,3,3); g2.fillOval(x+19,y+10+oY,3,3); }
        else { g2.fillOval(x+12,y+9+oY,6,5); g2.fillOval(x+19,y+9+oY,6,5); g2.setColor(new Color(50,50,50)); g2.fillOval(x+14,y+10+oY,3,3); g2.fillOval(x+21,y+10+oY,3,3); }
        g2.setColor(new Color(200,100,80)); g2.drawArc(x+14,y+12+oY,8,5,200,140);
        g2.setColor(new Color(20,120,20)); g2.fillArc(x+8,y-1+oY,20,10,0,180);
        g2.fillRect(indoEsquerda?x+5:x+19,y+3+oY,12,3);
    }

    private void desenharParticulas(Graphics2D g2) {
        for (Particula p : particulas) {
            int a = Math.max(0,Math.min(255,p.vida*6));
            g2.setColor(new Color(p.cor.getRed(),p.cor.getGreen(),p.cor.getBlue(),a));
            g2.fillOval((int)p.x,(int)p.y,4,4);
        }
    }

    private void desenharMensagens(Graphics2D g2) {
        for (MsgFlutuante m : mensagens) {
            int a = Math.max(0,Math.min(255,m.vida*5));
            g2.setFont(new Font("Arial",Font.BOLD,m.tamanho));
            g2.setColor(new Color(0,0,0,a/3)); g2.drawString(m.texto,(int)m.x+1,(int)m.y+1);
            g2.setColor(new Color(m.cor.getRed(),m.cor.getGreen(),m.cor.getBlue(),a));
            g2.drawString(m.texto,(int)m.x,(int)m.y);
        }
    }

    // ======================= HUD MELHORADO =======================
    private void desenharHUD(Graphics2D g2) {
        // Barra superior escura
        g2.setColor(new Color(15,15,20,220));
        g2.fillRect(0, 0, TELA_W, 60);
        g2.setColor(new Color(60,60,70));
        g2.drawLine(0, 60, TELA_W, 60);

        // Retrato do jogador
        g2.setColor(new Color(30,30,35));
        g2.fillRoundRect(6, 4, 48, 52, 6, 6);
        g2.setColor(new Color(50,200,50));
        g2.setStroke(new BasicStroke(2)); g2.drawRoundRect(6,4,48,52,6,6); g2.setStroke(new BasicStroke(1));
        // Mini face
        g2.setColor(new Color(240,200,160)); g2.fillOval(16,10,28,28);
        g2.setColor(new Color(80,50,30)); g2.fillArc(16,8,28,20,0,180);
        g2.setColor(new Color(20,120,20)); g2.fillArc(15,6,30,12,0,180);
        g2.setColor(Color.WHITE); g2.fillOval(22,20,7,5); g2.fillOval(31,20,7,5);
        g2.setColor(new Color(50,50,50)); g2.fillOval(24,21,3,3); g2.fillOval(33,21,3,3);
        g2.setColor(new Color(200,100,80)); g2.drawArc(26,24,8,4,200,140);
        // Nivel badge
        g2.setColor(new Color(255,215,0));
        g2.setFont(new Font("Arial",Font.BOLD,11));
        g2.fillRoundRect(10,40,40,14,4,4);
        g2.setColor(new Color(30,20,0));
        String lvlStr = "Nv." + nivelJogador;
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(lvlStr, 30-fm.stringWidth(lvlStr)/2, 51);

        // HP Bar
        int hpX=62, hpY=6, hpW=200, hpH=18;
        g2.setColor(new Color(40,10,10));
        g2.fillRoundRect(hpX, hpY, hpW, hpH, 6, 6);
        float hpPct = (float)pVida/pVidaMax;
        Color hpC1 = hpPct>0.5f?new Color(40,180,40):hpPct>0.25f?new Color(200,170,40):new Color(200,40,40);
        Color hpC2 = hpPct>0.5f?new Color(80,220,80):hpPct>0.25f?new Color(240,210,60):new Color(240,70,70);
        GradientPaint hpGrad = new GradientPaint(hpX,hpY,hpC2,hpX,hpY+hpH,hpC1);
        g2.setPaint(hpGrad);
        g2.fillRoundRect(hpX, hpY, (int)(hpW*hpPct), hpH, 6, 6);
        g2.setColor(new Color(255,255,255,40));
        g2.fillRoundRect(hpX, hpY, (int)(hpW*hpPct), hpH/2, 6, 6);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial",Font.BOLD,12));
        String hpStr = pVida + " / " + pVidaMax;
        fm = g2.getFontMetrics();
        g2.drawString(hpStr, hpX+hpW/2-fm.stringWidth(hpStr)/2, hpY+14);
        // HP icon
        g2.setColor(new Color(255,80,80));
        g2.setFont(new Font("Arial",Font.BOLD,14));
        g2.drawString("HP", hpX+3, hpY+14);

        // XP Bar (full width under HP)
        int xpX=62, xpY=hpY+hpH+3, xpW=200, xpH=10;
        g2.setColor(new Color(10,10,50));
        g2.fillRoundRect(xpX, xpY, xpW, xpH, 4, 4);
        float xpPct = (float)xpAtual/xpProxNivel;
        GradientPaint xpGrad = new GradientPaint(xpX,xpY,new Color(60,120,255),xpX,xpY+xpH,new Color(100,160,255));
        g2.setPaint(xpGrad);
        g2.fillRoundRect(xpX, xpY, (int)(xpW*xpPct), xpH, 4, 4);
        g2.setColor(new Color(200,220,255));
        g2.setFont(new Font("Arial",Font.PLAIN,8));
        g2.drawString("XP "+xpAtual+"/"+xpProxNivel, xpX+4, xpY+8);

        // Stats centrais
        int cx = 280;
        g2.setFont(new Font("Arial",Font.BOLD,13));

        // Wave
        g2.setColor(new Color(30,30,35,200));
        g2.fillRoundRect(cx, 5, 90, 22, 6, 6);
        g2.setColor(new Color(255,120,80));
        g2.drawString("WAVE " + (waveAtual+1), cx+8, 21);

        // Barra de progresso da wave
        if (!entreWaves) {
            g2.setColor(new Color(40,40,40));
            g2.fillRoundRect(cx, 30, 90, 6, 3, 3);
            float wp = (float)waveTimer/waveDuracao;
            g2.setColor(new Color(255,180,50));
            g2.fillRoundRect(cx, 30, (int)(90*wp), 6, 3, 3);
        }

        // Timer
        g2.setColor(new Color(30,30,35,200));
        g2.fillRoundRect(cx+100, 5, 75, 22, 6, 6);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Consolas",Font.BOLD,14));
        g2.drawString(String.format("%02d:%02d",tempoJogo/60,tempoJogo%60), cx+112, 22);

        // Kills
        g2.setColor(new Color(30,30,35,200));
        g2.fillRoundRect(cx+185, 5, 85, 22, 6, 6);
        g2.setFont(new Font("Arial",Font.BOLD,12));
        g2.setColor(new Color(200,200,200));
        g2.drawString("Kills: "+totalKills, cx+193, 21);

        // Inimigos vivos
        g2.setColor(new Color(30,30,35,200));
        g2.fillRoundRect(cx+280, 5, 90, 22, 6, 6);
        g2.setColor(new Color(255,140,140));
        g2.drawString("Vivos: "+inimigos.size(), cx+288, 21);

        // Armor
        if (armor > 0) {
            g2.setColor(new Color(30,30,35,200));
            g2.fillRoundRect(cx+185, 30, 85, 18, 4, 4);
            g2.setColor(new Color(150,180,255));
            g2.setFont(new Font("Arial",Font.BOLD,10));
            g2.drawString("Armadura: "+armor, cx+190, 43);
        }

        // Combo indicator
        if (comboAtual >= 3) {
            int comboAlpha = Math.min(255, comboTimer*4);
            float scale = 1.0f + comboAtual*0.02f;
            g2.setFont(new Font("Arial",Font.BOLD,(int)(18*scale)));
            Color comboColor;
            if (comboAtual >= 50) comboColor = new Color(255,50,255,comboAlpha);
            else if (comboAtual >= 25) comboColor = new Color(255,215,0,comboAlpha);
            else if (comboAtual >= 10) comboColor = new Color(255,150,50,comboAlpha);
            else comboColor = new Color(200,200,200,comboAlpha);
            g2.setColor(new Color(0,0,0,comboAlpha/2));
            g2.drawString(comboAtual+"x COMBO", TELA_W/2-40+1, 95+1);
            g2.setColor(comboColor);
            g2.drawString(comboAtual+"x COMBO", TELA_W/2-40, 95);
        }

        // Dano total (canto)
        g2.setFont(new Font("Arial",Font.PLAIN,10));
        g2.setColor(new Color(150,150,150,100));
        g2.drawString("DMG Total: "+danoTotal, TELA_W/2-35, TELA_H-8);
        g2.drawString("Max Combo: "+maxCombo, TELA_W/2+50, TELA_H-8);
    }

    private void desenharBarraArmas(Graphics2D g2) {
        // Barra de armas na parte inferior
        int barW = 5*80+20;
        int barX = (TELA_W-barW)/2;
        int barY = TELA_H-50;

        g2.setColor(new Color(15,15,20,200));
        g2.fillRoundRect(barX-5, barY-5, barW+10, 45, 8, 8);
        g2.setColor(new Color(50,50,60));
        g2.drawRoundRect(barX-5, barY-5, barW+10, 45, 8, 8);

        for (int i = 0; i < 5; i++) {
            int ix = barX+10+i*80;
            boolean ativo = armaNivel[i] > 0;
            float cdPct = ativo ? 1f-(float)armaCooldown[i]/Math.max(1,armaCooldownMax[i]-armaNivel[i]*5) : 0;

            // Slot
            g2.setColor(ativo?new Color(30,50,30):new Color(25,25,30));
            g2.fillRoundRect(ix, barY, 70, 32, 5, 5);

            // Cooldown overlay
            if (ativo && cdPct < 1) {
                g2.setColor(new Color(0,0,0,100));
                g2.fillRoundRect(ix, barY, (int)(70*(1-cdPct)), 32, 5, 5);
            }

            // Borda
            g2.setColor(ativo?armaCores[i].darker():new Color(50,50,55));
            g2.drawRoundRect(ix, barY, 70, 32, 5, 5);

            // Nome e nivel
            g2.setFont(new Font("Arial",Font.BOLD,9));
            g2.setColor(ativo?armaCores[i]:new Color(70,70,70));
            g2.drawString(armaNomes[i], ix+3, barY+12);

            if (ativo) {
                // Nivel badges
                g2.setFont(new Font("Arial",Font.BOLD,10));
                g2.setColor(new Color(255,215,0));
                g2.drawString("Lv"+armaNivel[i], ix+3, barY+26);
                // Nivel dots
                for (int d=0; d<armaNivel[i]&&d<8; d++) {
                    g2.setColor(armaCores[i]);
                    g2.fillOval(ix+30+d*5, barY+22, 4, 4);
                }
            }
        }
    }

    private void desenharKillFeed(Graphics2D g2) {
        int kx = TELA_W-200, ky = 65;
        g2.setFont(new Font("Arial",Font.PLAIN,10));
        for (int i=0; i<killFeed.size(); i++) {
            int a = Math.min(200, killFeedTimer.get(i)*3);
            g2.setColor(new Color(0,0,0,a/2));
            g2.fillRoundRect(kx, ky+i*16, 190, 14, 3, 3);
            g2.setColor(new Color(200,200,200,a));
            g2.drawString("x "+killFeed.get(i), kx+4, ky+i*16+11);
        }
    }

    private void desenharMinimapa(Graphics2D g2) {
        int ms=130, mx=8, my=TELA_H-ms-55;
        g2.setColor(new Color(10,10,15,210));
        g2.fillRoundRect(mx-4, my-4, ms+8, ms+8, 8, 8);
        g2.setColor(new Color(50,50,58));
        g2.fillRect(mx,my,ms,ms);
        g2.setColor(new Color(60,60,65));
        g2.drawRect(mx,my,ms,ms);
        float sx=(float)ms/MAPA_W, sy=(float)ms/MAPA_H;
        // Ruas
        g2.setColor(new Color(70,70,75));
        for (int xi=0;xi<MAPA_W;xi+=250) g2.drawLine(mx+(int)(xi*sx),my,mx+(int)(xi*sx),my+ms);
        for (int yi=0;yi<MAPA_H;yi+=250) g2.drawLine(mx,my+(int)(yi*sy),mx+ms,my+(int)(yi*sy));
        // Parques
        g2.setColor(new Color(50,130,40,100));
        for (int[] p : parques) g2.fillRect(mx+(int)(p[0]*sx),my+(int)(p[1]*sy),Math.max(2,(int)(p[2]*sx)),Math.max(2,(int)(p[3]*sy)));
        // Inimigos
        for (Inimigo ini : inimigos) {
            g2.setColor(ini.isBoss?new Color(255,255,50,220):new Color(255,55,55,160));
            int s = ini.isBoss?5:2;
            g2.fillRect(mx+(int)(ini.x*sx),my+(int)(ini.y*sy),s,s);
        }
        // XP
        g2.setColor(new Color(80,200,255,80));
        for (XPGem gem : xpGems) g2.fillRect(mx+(int)(gem.x*sx),my+(int)(gem.y*sy),1,1);
        // Viewport
        g2.setColor(new Color(255,255,255,50));
        g2.drawRect(mx+(int)(camX*sx),my+(int)(camY*sy),(int)(TELA_W*sx),(int)(TELA_H*sy));
        // Jogador
        g2.setColor(new Color(50,255,50));
        g2.fillOval(mx+(int)(px*sx)-3,my+(int)(py*sy)-3,6,6);
        // Label
        g2.setFont(new Font("Arial",Font.BOLD,9));
        g2.setColor(new Color(180,180,180));
        g2.drawString("MAPA", mx+ms/2-12, my-6);
    }

    // ======================= TELAS =======================
    private void desenharTelaInicial(Graphics2D g2) {
        g2.setColor(new Color(25,25,30)); g2.fillRect(0,0,TELA_W,TELA_H);
        // Skyline
        for (int i=0;i<18;i++) {
            int bx=i*62+3, bh=80+((i*37)%90);
            g2.setColor(new Color(40+i*2,38+i*2,42+i*2)); g2.fillRect(bx,TELA_H-bh,58,bh);
            g2.setColor(new Color(170,200,235,80));
            for (int jy=TELA_H-bh+10;jy<TELA_H-5;jy+=16) for (int jx=bx+8;jx<bx+52;jx+=16) g2.fillRect(jx,jy,8,8);
        }
        g2.setColor(new Color(0,0,0,150)); g2.fillRect(0,0,TELA_W,TELA_H);

        g2.setFont(new Font("Arial",Font.BOLD,64));
        String t="ECO SURVIVORS"; FontMetrics fm=g2.getFontMetrics(); int tx=(TELA_W-fm.stringWidth(t))/2;
        g2.setColor(new Color(0,50,0)); g2.drawString(t,tx+3,113);
        g2.setColor(new Color(70,255,70)); g2.drawString(t,tx,110);

        g2.setFont(new Font("Arial",Font.ITALIC,17));
        String sub="Sobreviva as hordas de lixo na metropole e salve o planeta!";
        fm=g2.getFontMetrics(); g2.setColor(new Color(190,190,190)); g2.drawString(sub,(TELA_W-fm.stringWidth(sub))/2,145);

        g2.setFont(new Font("Arial",Font.BOLD,14));
        String[] info = {
            "WASD / Setas - Mover o eco-heroi","Auto-ataque: suas armas disparam sozinhas!",
            "Colete gemas XP dos inimigos derrotados","A cada nivel, escolha 1 de 3 upgrades",
            "","ARMAS: Folha | Aura | Garrafa | Raio | Chuva",
            "","12 TIPOS DE INIMIGOS:",
            "Saco | Lata | Garrafa | Pneu | Bateria | Gosma",
            "Sacola Fantasma | Copo | Papel | Pilha | Oleo | Entulho",
            "","3 BOSSES: Lixao Toxico | Caminhao de Lixo | Nuvem de Poluicao",
            "Boss a cada 5 waves! Dificuldade escalante!"
        };
        int iy=185;
        for (String s : info) {
            fm=g2.getFontMetrics();
            if (s.startsWith("ARMAS")||s.startsWith("12 ")||s.startsWith("3 BOSSES")) { g2.setColor(new Color(255,200,70)); g2.setFont(new Font("Arial",Font.BOLD,14)); }
            else { g2.setColor(new Color(200,220,200)); g2.setFont(new Font("Arial",Font.PLAIN,13)); }
            fm=g2.getFontMetrics(); g2.drawString(s,(TELA_W-fm.stringWidth(s))/2,iy); iy+=22;
        }

        g2.setFont(new Font("Arial",Font.BOLD,30));
        String ini="Pressione ENTER"; fm=g2.getFontMetrics();
        if ((System.currentTimeMillis()/500)%2==0) { g2.setColor(new Color(255,255,100)); g2.drawString(ini,(TELA_W-fm.stringWidth(ini))/2,TELA_H-45); }
    }

    private void desenharMenuUpgrade(Graphics2D g2) {
        g2.setColor(new Color(0,0,0,190)); g2.fillRect(0,0,TELA_W,TELA_H);
        g2.setFont(new Font("Arial",Font.BOLD,30));
        String t="NIVEL "+nivelJogador+" - ESCOLHA UM UPGRADE!";
        FontMetrics fm=g2.getFontMetrics(); g2.setColor(new Color(255,215,0)); g2.drawString(t,(TELA_W-fm.stringWidth(t))/2,80);
        int cW=280,cH=220,gap=30,startX=(TELA_W-(cW*3+gap*2))/2,cY=120;
        for (int i=0;i<3;i++) {
            int cx=startX+i*(cW+gap); int op=opcoesUpgrade[i]; boolean sel=(upgradeSelecionado==i);
            g2.setColor(sel?new Color(25,55,25):new Color(20,20,25));
            g2.fillRoundRect(cx,cY,cW,cH,12,12);
            g2.setColor(sel?new Color(100,255,100):new Color(60,60,65));
            g2.setStroke(new BasicStroke(sel?3:1)); g2.drawRoundRect(cx,cY,cW,cH,12,12); g2.setStroke(new BasicStroke(1));
            String nome,desc; int nAt; Color cc;
            if (op<5) { nome=armaNomes[op]; desc=armaDesc[op]; nAt=armaNivel[op]; cc=armaCores[op]; }
            else if (op==5) { nome="Vida +25"; desc="Aumenta vida maxima em 25 e cura 25 HP"; nAt=-1; cc=new Color(255,100,100); }
            else if (op==6) { nome="Velocidade+"; desc="Aumenta velocidade de movimento permanente"; nAt=-1; cc=new Color(100,150,255); }
            else if (op==7) { nome="Cura Total"; desc="Restaura toda a vida do personagem"; nAt=-1; cc=new Color(255,200,255); }
            else { nome="Armadura +2"; desc="Reduz dano recebido em 2 pontos permanente"; nAt=-1; cc=new Color(150,180,255); }
            g2.setFont(new Font("Arial",Font.BOLD,17)); g2.setColor(cc); g2.drawString(nome,cx+15,cY+35);
            if (nAt>=0) { g2.setFont(new Font("Arial",Font.PLAIN,12)); g2.setColor(new Color(180,180,180)); g2.drawString(nAt==0?"NOVO!":"Nv."+nAt+" -> "+(nAt+1),cx+15,cY+55); }
            g2.setFont(new Font("Arial",Font.PLAIN,13)); g2.setColor(new Color(190,190,190));
            String[] pal=desc.split(" "); StringBuilder ln=new StringBuilder(); int ly=cY+85;
            for (String p2 : pal) { if (g2.getFontMetrics().stringWidth(ln+p2+" ")>cW-30) { g2.drawString(ln.toString(),cx+15,ly); ly+=18; ln=new StringBuilder(); } ln.append(p2).append(" "); }
            if (ln.length()>0) g2.drawString(ln.toString(),cx+15,ly);
            g2.setFont(new Font("Arial",Font.BOLD,16)); g2.setColor(sel?new Color(255,255,100):new Color(120,120,120));
            g2.drawString("["+(i+1)+"]",cx+cW/2-12,cY+cH-15);
        }
        g2.setFont(new Font("Arial",Font.BOLD,15)); g2.setColor(new Color(180,180,180));
        String inst="1 / 2 / 3 para escolher | Setas + ENTER"; fm=g2.getFontMetrics();
        g2.drawString(inst,(TELA_W-fm.stringWidth(inst))/2,cY+cH+45);
    }

    private void desenharEntreWaves(Graphics2D g2) {
        int a=Math.min(220,waveIntervalo*3);
        g2.setColor(new Color(0,0,0,a/2)); g2.fillRect(0,TELA_H/2-50,TELA_W,100);
        g2.setFont(new Font("Arial",Font.BOLD,40)); String txt;
        boolean isBossWave = (waveAtual+1)%bossWaveIntervalo==0;
        if (isBossWave) { txt="BOSS WAVE "+(waveAtual+2)+" CHEGANDO!"; g2.setColor(new Color(255,60,60,a)); }
        else { txt="WAVE "+(waveAtual+2)+" SE APROXIMA..."; g2.setColor(new Color(255,200,50,a)); }
        FontMetrics fm=g2.getFontMetrics(); g2.drawString(txt,(TELA_W-fm.stringWidth(txt))/2,TELA_H/2+12);
    }

    private void desenharPausa(Graphics2D g2) {
        g2.setColor(new Color(0,0,0,180)); g2.fillRect(0,0,TELA_W,TELA_H);
        g2.setFont(new Font("Arial",Font.BOLD,50)); FontMetrics fm=g2.getFontMetrics();
        g2.setColor(Color.WHITE); g2.drawString("PAUSADO",(TELA_W-fm.stringWidth("PAUSADO"))/2,TELA_H/2-10);
        g2.setFont(new Font("Arial",Font.PLAIN,20)); fm=g2.getFontMetrics();
        g2.setColor(new Color(180,180,180)); g2.drawString("P para continuar",(TELA_W-fm.stringWidth("P para continuar"))/2,TELA_H/2+25);
    }

    private void desenharGameOver(Graphics2D g2) {
        g2.setColor(new Color(0,0,0,210)); g2.fillRect(0,0,TELA_W,TELA_H);
        g2.setFont(new Font("Arial",Font.BOLD,60)); FontMetrics fm=g2.getFontMetrics();
        g2.setColor(new Color(255,50,50)); g2.drawString("GAME OVER",(TELA_W-fm.stringWidth("GAME OVER"))/2,TELA_H/2-100);
        g2.setFont(new Font("Arial",Font.BOLD,18)); g2.setColor(Color.WHITE);
        String[] stats = {
            "Nivel: "+nivelJogador, "Wave: "+(waveAtual+1), "Kills: "+totalKills,
            "Dano total: "+danoTotal, "Max combo: "+maxCombo,
            String.format("Tempo: %02d:%02d",tempoJogo/60,tempoJogo%60)
        };
        int sy=TELA_H/2-50;
        for (String s : stats) { fm=g2.getFontMetrics(); g2.drawString(s,(TELA_W-fm.stringWidth(s))/2,sy); sy+=28; }
        g2.setFont(new Font("Arial",Font.BOLD,24));
        if ((System.currentTimeMillis()/600)%2==0) { g2.setColor(new Color(255,255,100)); fm=g2.getFontMetrics(); g2.drawString("ENTER para jogar novamente",(TELA_W-fm.stringWidth("ENTER para jogar novamente"))/2,sy+35); }
    }

    // ======================= INPUT =======================
    @Override
    public void keyPressed(KeyEvent e) {
        int k=e.getKeyCode();
        if (!jogoIniciado) { if (k==KeyEvent.VK_ENTER) jogoIniciado=true; return; }
        if (gameOver) { if (k==KeyEvent.VK_ENTER) reiniciarJogo(); return; }
        if (escolhendoUpgrade) {
            if (k==KeyEvent.VK_1||k==KeyEvent.VK_NUMPAD1) { aplicarUpgrade(opcoesUpgrade[0]); return; }
            if (k==KeyEvent.VK_2||k==KeyEvent.VK_NUMPAD2) { aplicarUpgrade(opcoesUpgrade[1]); return; }
            if (k==KeyEvent.VK_3||k==KeyEvent.VK_NUMPAD3) { aplicarUpgrade(opcoesUpgrade[2]); return; }
            if (k==KeyEvent.VK_LEFT||k==KeyEvent.VK_A) upgradeSelecionado=Math.max(0,upgradeSelecionado-1);
            if (k==KeyEvent.VK_RIGHT||k==KeyEvent.VK_D) upgradeSelecionado=Math.min(2,upgradeSelecionado+1);
            if (k==KeyEvent.VK_ENTER) aplicarUpgrade(opcoesUpgrade[upgradeSelecionado]);
            return;
        }
        if (k==KeyEvent.VK_P) { jogoPausado=!jogoPausado; return; }
        if (jogoPausado) return;
        if (k==KeyEvent.VK_W||k==KeyEvent.VK_UP) movCima=true;
        if (k==KeyEvent.VK_S||k==KeyEvent.VK_DOWN) movBaixo=true;
        if (k==KeyEvent.VK_A||k==KeyEvent.VK_LEFT) movEsq=true;
        if (k==KeyEvent.VK_D||k==KeyEvent.VK_RIGHT) movDir=true;
    }

    @Override public void keyReleased(KeyEvent e) {
        int k=e.getKeyCode();
        if (k==KeyEvent.VK_W||k==KeyEvent.VK_UP) movCima=false;
        if (k==KeyEvent.VK_S||k==KeyEvent.VK_DOWN) movBaixo=false;
        if (k==KeyEvent.VK_A||k==KeyEvent.VK_LEFT) movEsq=false;
        if (k==KeyEvent.VK_D||k==KeyEvent.VK_RIGHT) movDir=false;
    }
    @Override public void keyTyped(KeyEvent e) {}

    private void reiniciarJogo() {
        px=MAPA_W/2f; py=MAPA_H/2f; pVida=100; pVidaMax=100; pVelBase=3.2f; armor=0;
        xpAtual=0; xpProxNivel=20; nivelJogador=1;
        armaNivel=new int[]{1,0,0,0,0}; armaCooldown=new int[]{0,0,0,0,0};
        inimigos.clear(); projeteis.clear(); xpGems.clear(); particulas.clear(); mensagens.clear();
        killFeed.clear(); killFeedTimer.clear();
        waveAtual=0; waveTimer=0; spawnRate=60; inimigosPorSpawn=1; waveDuracao=1800;
        entreWaves=false; bossAtivo=false;
        totalKills=0; tempoJogo=0; contTempo=0; danoTotal=0; maxCombo=0; comboAtual=0; comboTimer=0;
        gameOver=false; escolhendoUpgrade=false; invencivel=0; auraTimer=0; raioTimer=0;
        raioAnguloAtivo=-1; orbitaAngulo=0;
    }

    // ======================= CLASSES =======================
    static class Inimigo {
        float x,y,velocidade;
        int tipo,vida,vidaMax,tamanho,dano,xpDrop;
        boolean isBoss=false;
        String bossNome="BOSS";
        int flashTimer=0, knockbackTimer=0, orbitaHitCooldown=0;
        float knockbackX,knockbackY;

        Inimigo(float x,float y,int tipo,int wave) {
            this.x=x; this.y=y; this.tipo=tipo;
            float wb=1+wave*0.15f;
            switch(tipo) {
                case 0:  vida=(int)(15*wb); velocidade=1.2f; tamanho=26; dano=5; xpDrop=2; break;
                case 1:  vida=(int)(20*wb); velocidade=1.5f; tamanho=24; dano=7; xpDrop=3; break;
                case 2:  vida=(int)(12*wb); velocidade=1.9f; tamanho=22; dano=4; xpDrop=2; break;
                case 3:  vida=(int)(40*wb); velocidade=0.7f; tamanho=30; dano=10; xpDrop=5; break;
                case 4:  vida=(int)(25*wb); velocidade=1.0f; tamanho=28; dano=12; xpDrop=6; break;
                case 5:  vida=(int)(30*wb); velocidade=1.3f; tamanho=28; dano=8; xpDrop=4; break;
                case 6:  vida=(int)(10*wb); velocidade=2.0f; tamanho=24; dano=3; xpDrop=3; break; // Sacola fantasma
                case 7:  vida=(int)(18*wb); velocidade=1.6f; tamanho=22; dano=6; xpDrop=3; break; // Copo
                case 8:  vida=(int)(14*wb); velocidade=1.8f; tamanho=20; dano=8; xpDrop=3; break; // Papel cortante
                case 9:  vida=(int)(35*wb); velocidade=0.9f; tamanho=26; dano=15; xpDrop=7; break; // Pilha radioativa
                case 10: vida=(int)(28*wb); velocidade=1.1f; tamanho=28; dano=6; xpDrop=4; break; // Oleo
                case 11: vida=(int)(50*wb); velocidade=0.6f; tamanho=34; dano=14; xpDrop=8; break; // Entulho pesado
                default: vida=(int)(20*wb); velocidade=1.2f; tamanho=26; dano=6; xpDrop=3; break;
            }
            vidaMax=vida;
        }
        Color getCor() {
            switch(tipo) {
                case 0: return new Color(55,55,55);   case 1: return new Color(200,65,65);
                case 2: return new Color(70,170,70);   case 3: return new Color(45,45,45);
                case 4: return new Color(200,175,0);   case 5: return new Color(90,140,45);
                case 6: return new Color(210,210,220); case 7: return new Color(220,220,230);
                case 8: return new Color(235,225,195); case 9: return new Color(100,255,50);
                case 10:return new Color(40,30,15);    case 11:return new Color(130,120,100);
                default:return new Color(100,80,60);
            }
        }
    }

    static class Projetil {
        float x,y,vx,vy; int dano,tipo,vida; boolean perfura;
        Projetil(float x,float y,float vx,float vy,int dano,int tipo,boolean perfura) {
            this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.dano=dano;this.tipo=tipo;this.perfura=perfura;this.vida=120;
        }
    }

    static class XPGem {
        float x,y; int valor,timer; boolean grande;
        XPGem(float x,float y,int valor,boolean grande) { this.x=x;this.y=y;this.valor=valor;this.grande=grande;this.timer=0; }
    }

    static class Particula {
        float x,y,vx,vy; int vida; Color cor;
        Particula(float x,float y,Color cor) { this(x,y,cor,25); }
        Particula(float x,float y,Color cor,int vida) {
            this.x=x;this.y=y;this.cor=cor;
            Random r=new Random(); vx=(r.nextFloat()-0.5f)*5; vy=(r.nextFloat()-0.5f)*5; this.vida=vida;
        }
        void atualizar() { x+=vx;y+=vy;vy+=0.08f;vida--; }
    }

    static class MsgFlutuante {
        float x,y; String texto; Color cor; int vida,tamanho;
        MsgFlutuante(float x,float y,String texto,Color cor,int dur) { this.x=x;this.y=y;this.texto=texto;this.cor=cor;this.vida=dur;this.tamanho=14; }
        void atualizar() { y-=1f;vida--; }
    }

    // ======================= MAIN =======================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("ECO SURVIVORS");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setResizable(false);
            EcoGame game = new EcoGame();
            f.add(game); f.pack(); f.setLocationRelativeTo(null); f.setVisible(true);
            game.requestFocusInWindow();
        });
    }
}
