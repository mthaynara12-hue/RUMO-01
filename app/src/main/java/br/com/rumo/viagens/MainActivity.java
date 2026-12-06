package br.com.rumo.viagens;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

public class MainActivity extends Activity {

    // Cores
    private static final int DEEP = 0xFF0F3D3E, CORAL = 0xFFFF6243, TEAL = 0xFF14A89A, OK = 0xFF0E8F62;
    private static final int INK = 0xFF10292B, MUTE = 0xFF5A6F70, LINE = 0xFFDFE9E7, SOFT = 0xFFF2F7F6;
    private static final int BG = 0xFFF7FAF9, WHITE = 0xFFFFFFFF, SEL = 0xFFEFFAF8;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final Locale BR = new Locale("pt", "BR");
    private static final DateTimeFormatter F_DAY = DateTimeFormatter.ofPattern("dd 'de' MMM", BR);
    private static final DateTimeFormatter F_WEEK = DateTimeFormatter.ofPattern("EEE", BR);
    private static final DateTimeFormatter F_NUM = DateTimeFormatter.ofPattern("dd/MM/yyyy", BR);

    // Estado da viagem
    private int dest = 0, origin = 0, pax = 2, fl = 1, st = 0;
    private String sty = "mid";
    private LocalDate d1, d2;
    private final TreeSet<Integer> tours = new TreeSet<>();
    private final Set<String> extras = new HashSet<>();
    private final Set<String> favs = new HashSet<>();

    private SharedPreferences prefs;
    private NumberFormat money;

    // Telas
    private ScrollView scroll;
    private LinearLayout content;
    private SceneView scene;
    private TextView heroTitle, heroLead, btnD1, btnD2;
    private Spinner spOrigin, spDest, spPax, spSty;
    private final List<TextView> chipViews = new ArrayList<>();
    private LinearLayout flightsBox, staysBox, toursBox, extrasBox, daysBox, linesBox;
    private TextView flNote, rNote, pDates, pFrom, pTo, pName, tipView, totalView, instView, barTotal;
    private ScoreRingView ring;
    private View flightsSection, summarySection;

    private static final class Flight {
        final String lab, air, info, dep;
        final int price;

        Flight(String lab, String air, String info, String dep, int price) {
            this.lab = lab; this.air = air; this.info = info; this.dep = dep; this.price = price;
        }
    }

    private static final class Calc {
        int n, fl, st, to, e, sub, disc, tot;
    }

    // ------------------------------------------------------------------ ciclo de vida

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs = getSharedPreferences("rumo", MODE_PRIVATE);
        favs.addAll(prefs.getStringSet("fav", Collections.<String>emptySet()));
        money = NumberFormat.getCurrencyInstance(BR);
        money.setMaximumFractionDigits(0);
        money.setMinimumFractionDigits(0);

        LocalDate today = LocalDate.now();
        d1 = today.plusDays(30);
        d2 = today.plusDays(35);
        if (saved != null && saved.getBoolean("saved", false)) restore(saved);
        else auto();

        buildUi();
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean("saved", true);
        out.putInt("dest", dest);
        out.putInt("origin", origin);
        out.putInt("pax", pax);
        out.putInt("fl", fl);
        out.putInt("st", st);
        out.putString("sty", sty);
        out.putLong("d1", d1.toEpochDay());
        out.putLong("d2", d2.toEpochDay());
        int[] t = new int[tours.size()];
        int i = 0;
        for (Integer x : tours) t[i++] = x;
        out.putIntArray("tours", t);
        out.putStringArrayList("extras", new ArrayList<>(extras));
    }

    private void restore(Bundle b) {
        dest = clamp(b.getInt("dest", 0), 0, Data.DESTS.length - 1);
        origin = clamp(b.getInt("origin", 0), 0, Data.ORIGINS.length - 1);
        pax = clamp(b.getInt("pax", 2), 1, 6);
        fl = clamp(b.getInt("fl", 1), 0, 2);
        st = clamp(b.getInt("st", 0), 0, 2);
        String s = b.getString("sty");
        sty = s != null ? s : "mid";
        d1 = LocalDate.ofEpochDay(b.getLong("d1", d1.toEpochDay()));
        d2 = LocalDate.ofEpochDay(b.getLong("d2", d2.toEpochDay()));
        tours.clear();
        int[] t = b.getIntArray("tours");
        if (t != null) for (int x : t) if (x >= 0 && x < cur().tours.length) tours.add(x);
        extras.clear();
        ArrayList<String> e = b.getStringArrayList("extras");
        if (e != null) extras.addAll(e);
    }

    // ------------------------------------------------------------------ montagem da tela

    private void buildUi() {
        LinearLayout root = vbox();
        root.setBackgroundColor(BG);

        // Barra superior
        LinearLayout top = hbox();
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setBackgroundColor(DEEP);
        top.setPadding(dp(16), dp(12), dp(16), dp(12));
        TextView logo = tv("✈", 15, WHITE, 2);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(oval(CORAL));
        top.addView(logo, sized(dp(30), dp(30), 0, dp(10)));
        top.addView(tv("Rumo", 22, WHITE, 3));
        root.addView(top, lp(MATCH, WRAP));

        // Conteúdo rolável
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        content = vbox();
        scroll.addView(content, new ScrollView.LayoutParams(MATCH, WRAP));
        root.addView(scroll, new LinearLayout.LayoutParams(MATCH, 0, 1f));

        content.addView(buildHero(), lp(MATCH, WRAP));

        flightsBox = vbox();
        flNote = tv("", 13, MUTE, 0);
        flightsSection = section("1", "Voo", flNote, flightsBox);
        content.addView(flightsSection, lp(MATCH, WRAP));

        staysBox = vbox();
        content.addView(section("2", "Hospedagem", tv("Hotéis, casas inteiras e pousadas lado a lado", 13, MUTE, 0), staysBox), lp(MATCH, WRAP));

        toursBox = vbox();
        content.addView(section("3", "Passeios e experiências", tv("Encaixamos cada passeio no seu roteiro", 13, MUTE, 0), toursBox), lp(MATCH, WRAP));

        extrasBox = vbox();
        content.addView(section("4", "Para viajar tranquilo", null, extrasBox), lp(MATCH, WRAP));

        daysBox = vbox();
        rNote = tv("", 13, MUTE, 0);
        content.addView(section(null, "Seu roteiro, dia a dia", rNote, daysBox), lp(MATCH, WRAP));

        summarySection = buildSummary();
        content.addView(summarySection, lp(MATCH, WRAP));

        TextView note = tv("Demonstração: destinos reais, mas companhias, hospedagens, preços e avaliações são fictícios.", 12, MUTE, 0);
        note.setPadding(dp(16), dp(18), dp(16), dp(28));
        content.addView(note, lp(MATCH, WRAP));

        // Barra inferior fixa
        LinearLayout bar = hbox();
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(DEEP);
        bar.setPadding(dp(16), dp(10), dp(16), dp(10));
        bar.setElevation(dp(8));
        LinearLayout bl = vbox();
        bl.addView(tv("Pacote completo", 12, 0xFFBFE0DC, 0));
        barTotal = tv("", 17, WHITE, 3);
        bl.addView(barTotal);
        bar.addView(bl, new LinearLayout.LayoutParams(0, WRAP, 1f));
        TextView seeSummary = button("Ver resumo", CORAL, WHITE, 15);
        seeSummary.setOnClickListener(v -> scrollToView(summarySection));
        bar.addView(seeSummary, lp(WRAP, dp(44)));
        root.addView(bar, lp(MATCH, WRAP));

        setContentView(root);
    }

    private View buildHero() {
        FrameLayout hero = new FrameLayout(this);
        hero.setBackgroundColor(DEEP);
        scene = new SceneView(this);
        hero.addView(scene, new FrameLayout.LayoutParams(MATCH, MATCH));

        LinearLayout in = vbox();
        in.setPadding(dp(16), dp(26), dp(16), dp(20));

        heroTitle = tv("", 30, WHITE, 3);
        heroTitle.setShadowLayer(dp(8), 0, dp(1), 0x88000000);
        heroTitle.setLineSpacing(0, 1.05f);
        in.addView(heroTitle, lp(MATCH, WRAP));

        heroLead = tv("", 15, 0xFFEAF6F4, 0);
        heroLead.setShadowLayer(dp(6), 0, dp(1), 0x99000000);
        in.addView(heroLead, margins(lp(MATCH, WRAP), 0, dp(10), 0, dp(18)));

        // Cartão de busca
        LinearLayout card = vbox();
        card.setBackground(round(WHITE, 20, 0, 0));
        card.setElevation(dp(6));
        card.setPadding(dp(14), dp(10), dp(14), dp(14));

        String[] originNames = new String[Data.ORIGINS.length];
        for (int i = 0; i < originNames.length; i++)
            originNames[i] = Data.ORIGINS[i].city + " (" + Data.ORIGINS[i].code + ")";
        String[] destNames = new String[Data.DESTS.length];
        for (int i = 0; i < destNames.length; i++)
            destNames[i] = Data.DESTS[i].name + ", " + Data.DESTS[i].country;

        spOrigin = spinner(originNames, origin);
        spDest = spinner(destNames, dest);
        spPax = spinner(new String[]{"1", "2", "3", "4", "5", "6"}, pax - 1);
        spSty = spinner(Data.STYLE_NAMES, Math.max(0, Arrays.asList(Data.STYLE_IDS).indexOf(sty)));

        btnD1 = dateField();
        btnD1.setOnClickListener(v -> pickDate(true));
        btnD2 = dateField();
        btnD2.setOnClickListener(v -> pickDate(false));

        card.addView(field("Saindo de", spOrigin), topMargin(dp(4)));
        card.addView(field("Destino", spDest), topMargin(dp(10)));
        card.addView(pair(field("Ida", btnD1), field("Volta", btnD2)), topMargin(dp(10)));
        card.addView(pair(field("Viajantes", spPax), field("Perfil", spSty)), topMargin(dp(10)));

        TextView go = button("Montar meu pacote", CORAL, WHITE, 16);
        go.setOnClickListener(v -> {
            auto();
            render();
            scrollToView(flightsSection);
        });
        card.addView(go, margins(lp(MATCH, dp(50)), 0, dp(14), 0, 0));
        in.addView(card, lp(MATCH, WRAP));

        // Destinos populares
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setClipToPadding(false);
        LinearLayout chips = hbox();
        for (int i = 0; i < Data.DESTS.length; i++) {
            final int idx = i;
            TextView chip = tv(Data.DESTS[i].name, 14, WHITE, 2);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(16), 0, dp(16), 0);
            chip.setClickable(true);
            chip.setOnClickListener(v -> setDest(idx));
            chips.addView(chip, sized(WRAP, dp(40), 0, dp(8)));
            chipViews.add(chip);
        }
        hs.addView(chips);
        in.addView(hs, margins(lp(MATCH, WRAP), 0, dp(16), 0, 0));

        hero.addView(in, new FrameLayout.LayoutParams(MATCH, WRAP));

        // Os seletores só passam a reagir depois de prontos, para não apagar escolhas ao abrir.
        spOrigin.setOnItemSelectedListener(onPick(pos -> {
            if (pos != origin) { origin = pos; render(); }
        }));
        spDest.setOnItemSelectedListener(onPick(pos -> {
            if (pos != dest) setDest(pos);
        }));
        spPax.setOnItemSelectedListener(onPick(pos -> {
            if (pos + 1 != pax) { pax = pos + 1; render(); }
        }));
        spSty.setOnItemSelectedListener(onPick(pos -> {
            String s = Data.STYLE_IDS[pos];
            if (!s.equals(sty)) { sty = s; auto(); render(); }
        }));
        return hero;
    }

    private View buildSummary() {
        LinearLayout wrap = vbox();
        wrap.setPadding(dp(16), dp(26), dp(16), 0);

        LinearLayout card = vbox();
        card.setBackground(round(WHITE, 22, 1, LINE));
        card.setClipToOutline(true);
        card.setElevation(dp(3));

        LinearLayout pass = vbox();
        pass.setBackgroundColor(DEEP);
        pass.setPadding(dp(20), dp(18), dp(20), dp(18));
        pDates = tv("", 13, 0xFFBFE0DC, 0);
        pass.addView(pDates);
        LinearLayout route = hbox();
        route.setGravity(Gravity.CENTER_VERTICAL);
        pFrom = tv("", 28, WHITE, 3);
        pTo = tv("", 28, WHITE, 3);
        route.addView(pFrom);
        route.addView(dash(), new LinearLayout.LayoutParams(0, dp(2), 1f));
        route.addView(tv("✈", 20, WHITE, 0), sized(WRAP, WRAP, dp(8), dp(8)));
        route.addView(dash(), new LinearLayout.LayoutParams(0, dp(2), 1f));
        route.addView(pTo);
        pass.addView(route, margins(lp(MATCH, WRAP), 0, dp(4), 0, dp(4)));
        pName = tv("", 15, WHITE, 1);
        pass.addView(pName);
        card.addView(pass, lp(MATCH, WRAP));

        LinearLayout body = vbox();
        body.setPadding(dp(20), dp(20), dp(20), dp(20));

        LinearLayout score = hbox();
        score.setGravity(Gravity.CENTER_VERTICAL);
        score.setBackground(round(SOFT, 14, 0, 0));
        score.setPadding(dp(12), dp(12), dp(12), dp(12));
        ring = new ScoreRingView(this);
        score.addView(ring, sized(dp(64), dp(64), 0, dp(14)));
        LinearLayout sc = vbox();
        sc.addView(tv("Índice de excelência", 15, INK, 2));
        tipView = tv("", 13, MUTE, 0);
        sc.addView(tipView);
        score.addView(sc, new LinearLayout.LayoutParams(0, WRAP, 1f));
        body.addView(score, lp(MATCH, WRAP));

        linesBox = vbox();
        body.addView(linesBox, margins(lp(MATCH, WRAP), 0, dp(16), 0, 0));

        View div = new View(this);
        div.setBackgroundColor(LINE);
        body.addView(div, margins(lp(MATCH, dp(1)), 0, dp(14), 0, dp(14)));

        body.addView(tv("Total do pacote", 13, MUTE, 0));
        totalView = tv("", 32, INK, 3);
        body.addView(totalView);
        instView = tv("", 13, MUTE, 0);
        body.addView(instView, topMargin(dp(2)));

        TextView book = button("Reservar tudo de uma vez", CORAL, WHITE, 17);
        book.setOnClickListener(v -> showBooking());
        body.addView(book, margins(lp(MATCH, dp(52)), 0, dp(16), 0, 0));
        TextView sub = tv("Uma reserva, um pagamento, um suporte 24h.", 13, MUTE, 0);
        sub.setGravity(Gravity.CENTER);
        body.addView(sub, margins(lp(MATCH, WRAP), 0, dp(10), 0, 0));

        card.addView(body, lp(MATCH, WRAP));
        wrap.addView(card, lp(MATCH, WRAP));
        return wrap;
    }

    // ------------------------------------------------------------------ regras do pacote

    private Data.Dest cur() {
        return Data.DESTS[dest];
    }

    private int nights() {
        long n = ChronoUnit.DAYS.between(d1, d2);
        return (int) Math.max(1, Math.min(30, n));
    }

    private void fixDates() {
        LocalDate today = LocalDate.now();
        if (d1 == null || d1.isBefore(today)) d1 = today.plusDays(30);
        if (d2 == null || !d2.isAfter(d1)) d2 = d1.plusDays(5);
        if (ChronoUnit.DAYS.between(d1, d2) > 30) d2 = d1.plusDays(30);
    }

    private static String dur(double hours) {
        long m = Math.round(hours * 60);
        long mm = m % 60;
        return (m / 60) + "h" + (mm < 10 ? "0" : "") + mm;
    }

    private Flight[] flights() {
        Data.Dest d = cur();
        double b = d.fare * Data.ORIGINS[origin].factor, h = d.hours;
        return new Flight[]{
            new Flight("Mais barato", Data.AIRLINES[0], "1 escala · " + dur(h + 2.3), "05:50", (int) Math.round(b * .82)),
            new Flight("Melhor custo-benefício", Data.AIRLINES[1], "Direto · " + dur(h + .3), "09:15", (int) Math.round(b)),
            new Flight("Mais conforto", Data.AIRLINES[2], "Direto · assento extra + mala 23kg", "11:40", (int) Math.round(b * 1.24))
        };
    }

    private int stayCost(int i) {
        Data.Stay s = cur().stays[i];
        int n = nights();
        return "Casa inteira".equals(s.kind) ? s.price * n : s.price * n * (int) Math.ceil(pax / 2.0);
    }

    /** Escolhe voo, hospedagem, passeios e extras de acordo com o perfil. */
    private void auto() {
        final Data.Dest d = cur();
        boolean eco = "eco".equals(sty), lux = "lux".equals(sty);
        Integer[] order = new Integer[d.stays.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> Integer.compare(d.stays[a].price, d.stays[b].price));
        fl = eco ? 0 : lux ? 2 : 1;
        st = eco ? order[0] : lux ? order[order.length - 1] : order[1];

        int n = nights();
        int k = Math.min(d.tours.length, eco ? 2 : lux ? Math.max(n, 4) : 3);
        Integer[] to = new Integer[d.tours.length];
        for (int i = 0; i < to.length; i++) to[i] = i;
        Arrays.sort(to, (a, b) -> lux
                ? Integer.compare(d.tours[b].price, d.tours[a].price)
                : Integer.compare(d.tours[a].price, d.tours[b].price));
        tours.clear();
        for (int i = 0; i < k; i++) tours.add(to[i]);

        extras.clear();
        extras.add("tr");
        if (!eco) extras.add("se");
        if (lux) extras.add("ca");
    }

    private int extraCost(String id, int n) {
        switch (id) {
            case "tr": return 180;
            case "se": return 22 * pax * (n + 1);
            case "ca": return 165 * n;
            default: return 0;
        }
    }

    private Calc calc() {
        Calc c = new Calc();
        c.n = nights();
        c.fl = flights()[fl].price * pax * 2;
        c.st = stayCost(st);
        for (int i : tours) c.to += cur().tours[i].price * pax;
        for (String id : extras) c.e += extraCost(id, c.n);
        c.sub = c.fl + c.st + c.to + c.e;
        c.disc = tours.isEmpty() ? 0 : (int) Math.round((c.fl + c.st) * .08);
        c.tot = c.sub - c.disc;
        return c;
    }

    private int score() {
        double s = 50;
        Flight f = flights()[fl];
        if (f.info.startsWith("Direto")) s += 10;
        if (fl == 2) s += 5;
        double r = cur().stays[st].rate;
        s += r >= 4.9 ? 12 : r >= 4.7 ? 8 : 4;
        s += Math.min(13, tours.size() * 13.0 / Math.max(2, Math.min(nights(), 5)));
        if (extras.contains("tr")) s += 5;
        if (extras.contains("se")) s += 5;
        return (int) Math.min(100, Math.round(s));
    }

    private String tip() {
        if (!extras.contains("se")) return "Adicione o seguro viagem para ganhar pontos.";
        if (!extras.contains("tr")) return "Um transfer evita filas e imprevistos na chegada.";
        if (!flights()[fl].info.startsWith("Direto")) return "Um voo direto poupa horas da sua viagem.";
        if (tours.size() < Math.min(3, nights())) return "Mais um passeio deixa os dias completos.";
        return "Viagem de excelência: tudo conectado.";
    }

    private void setDest(int i) {
        if (i < 0 || i >= Data.DESTS.length) return;
        dest = i;
        if (spDest.getSelectedItemPosition() != i) spDest.setSelection(i);
        auto();
        render();
    }

    private void toggleFav(String key) {
        if (!favs.remove(key)) favs.add(key);
        prefs.edit().putStringSet("fav", new HashSet<>(favs)).apply();
        render();
    }

    // ------------------------------------------------------------------ desenho do estado

    private void render() {
        fixDates();
        Data.Dest d = cur();
        Data.Origin o = Data.ORIGINS[origin];
        int n = nights();
        Calc c = calc();
        Flight[] fs = flights();

        scene.setType(d.type);
        heroTitle.setText(d.name + ", do voo ao último passeio.");
        heroLead.setText(d.tag + " Ajuste qualquer item abaixo e o pacote se recalcula na hora.");
        btnD1.setText(d1.format(F_NUM));
        btnD2.setText(d2.format(F_NUM));
        for (int i = 0; i < chipViews.size(); i++) {
            TextView chip = chipViews.get(i);
            boolean on = i == dest;
            chip.setTextColor(on ? DEEP : WHITE);
            chip.setBackground(ripple(round(on ? WHITE : 0x990F3D3E, 99, 1, on ? WHITE : 0x55FFFFFF), 0x33FFFFFF));
        }

        // Voos
        flNote.setText(o.city + " → " + d.name + " · ida e volta · " + pax + " " + (pax > 1 ? "viajantes" : "viajante"));
        flightsBox.removeAllViews();
        for (int i = 0; i < fs.length; i++)
            flightsBox.addView(flightCard(fs[i], i), margins(lp(MATCH, WRAP), 0, 0, 0, dp(10)));

        // Hospedagens
        staysBox.removeAllViews();
        for (int i = 0; i < d.stays.length; i++)
            staysBox.addView(stayCard(d, i, n), margins(lp(MATCH, WRAP), 0, 0, 0, dp(12)));

        // Passeios
        toursBox.removeAllViews();
        for (int i = 0; i < d.tours.length; i++) {
            final int idx = i;
            Data.Tour t = d.tours[i];
            String price = t.price > 0 ? money(t.price) + " /pessoa" : "Grátis";
            toursBox.addView(checkRow(Data.tourEmoji(t.icon), Data.tourColor(t.icon), t.name, t.when, price,
                    tours.contains(i), v -> {
                        if (!tours.remove(idx)) tours.add(idx);
                        render();
                    }), margins(lp(MATCH, WRAP), 0, 0, 0, dp(10)));
        }

        // Extras
        extrasBox.removeAllViews();
        for (Data.Extra e : Data.EXTRAS) {
            final String id = e.id;
            extrasBox.addView(checkRow(e.emoji, SOFT, e.name, money(e.price) + " " + e.unit, null,
                    extras.contains(id), v -> {
                        if (!extras.remove(id)) extras.add(id);
                        render();
                    }), margins(lp(MATCH, WRAP), 0, 0, 0, dp(10)));
        }

        renderItinerary(d, o, n, fs[fl]);

        // Resumo
        pFrom.setText(o.code);
        pTo.setText(d.code);
        pName.setText(d.name + " · " + pax + " " + (pax > 1 ? "viajantes" : "viajante"));
        pDates.setText(fmt(d1) + " — " + fmt(d1.plusDays(n)) + " · " + n + " " + (n > 1 ? "noites" : "noite"));
        ring.setScore(score());
        tipView.setText(tip());

        linesBox.removeAllViews();
        linesBox.addView(lineRow("Voos ida e volta", money(c.fl), 0));
        linesBox.addView(lineRow("Hospedagem", money(c.st), 0), topMargin(dp(8)));
        linesBox.addView(lineRow("Passeios", money(c.to), 0), topMargin(dp(8)));
        linesBox.addView(lineRow("Extras", money(c.e), 0), topMargin(dp(8)));
        if (c.disc > 0) {
            linesBox.addView(lineRow("Desconto do pacote (8%)", "− " + money(c.disc), OK), topMargin(dp(8)));
        } else {
            linesBox.addView(tv("Inclua um passeio e ganhe 8% no voo + hospedagem", 13, MUTE, 0), topMargin(dp(8)));
        }
        totalView.setText(money(c.tot));
        barTotal.setText(money(c.tot));
        instView.setText("10x de " + money((int) Math.ceil(c.tot / 10.0)) + " sem juros · "
                + money((int) Math.round(c.tot * .95)) + " no Pix · "
                + money((int) Math.round(c.tot / (double) pax)) + " por pessoa");
    }

    private void renderItinerary(Data.Dest d, Data.Origin o, int n, Flight f) {
        Data.Stay h = d.stays[st];
        List<List<String>> days = new ArrayList<>();
        for (int i = 0; i <= n; i++) days.add(new ArrayList<>());

        List<String> first = days.get(0);
        first.add("Voo " + f.air + " às " + f.dep + " (" + f.info.split(" · ")[0].toLowerCase(BR) + ")");
        if (extras.contains("tr")) first.add("Transfer privativo até a hospedagem");
        if (extras.contains("ca")) first.add("Retirada do carro no aeroporto");
        first.add("Check-in: " + h.name);

        List<List<String>> mids = n > 1 ? days.subList(1, n) : Collections.singletonList(first);
        int k = 0;
        for (int i : tours) {
            Data.Tour t = d.tours[i];
            mids.get(k % mids.size()).add(t.name + " · " + t.when.toLowerCase(BR));
            k++;
        }
        days.get(n).add("Check-out e " + (extras.contains("tr") ? "transfer ao aeroporto" : "ida ao aeroporto"));
        days.get(n).add("Voo de volta para " + o.city);

        rNote.setText(n + " " + (n > 1 ? "noites" : "noite") + " · " + tours.size() + " "
                + (tours.size() == 1 ? "experiência" : "experiências"));

        daysBox.removeAllViews();
        for (int i = 0; i <= n; i++) {
            LocalDate date = d1.plusDays(i);
            List<String> items = days.get(i);
            boolean free = items.isEmpty();

            LinearLayout row = hbox();
            LinearLayout left = vbox();
            left.setGravity(Gravity.END);
            TextView dn = tv("Dia " + (i + 1), 15, INK, 3);
            dn.setGravity(Gravity.END);
            left.addView(dn, lp(MATCH, WRAP));
            TextView dd = tv(wd(date) + ",\n" + fmt(date), 12, MUTE, 0);
            dd.setGravity(Gravity.END);
            left.addView(dd, lp(MATCH, WRAP));
            row.addView(left, lp(dp(70), WRAP));

            View dot = new View(this);
            dot.setBackground(oval(free ? TEAL : CORAL));
            row.addView(dot, margins(lp(dp(12), dp(12)), dp(10), dp(6), dp(10), 0));

            LinearLayout card = vbox();
            card.setBackground(round(WHITE, 14, 1, LINE));
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            if (free) {
                card.addView(tv("Dia livre", 15, INK, 2));
                card.addView(tv("Tempo para descansar e explorar sem pressa.", 13, MUTE, 0));
            } else {
                String title = i == 0 ? "Chegada" : i == n ? "Volta para casa" : "Explorando " + d.name;
                card.addView(tv(title, 15, INK, 2));
                for (String it : items) card.addView(tv("•  " + it, 14, INK, 0), topMargin(dp(4)));
            }
            row.addView(card, new LinearLayout.LayoutParams(0, WRAP, 1f));
            daysBox.addView(row, margins(lp(MATCH, WRAP), 0, 0, 0, dp(12)));
        }
    }

    private View flightCard(Flight f, final int idx) {
        boolean sel = idx == fl;
        LinearLayout c = hbox();
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        c.setBackground(ripple(round(WHITE, 18, 2, sel ? CORAL : LINE), 0x220F3D3E));
        c.setClickable(true);

        LinearLayout left = vbox();
        left.addView(pill(f.lab, sel), lp(WRAP, WRAP));
        left.addView(tv(f.air, 17, INK, 2), topMargin(dp(6)));
        left.addView(tv("Saída " + f.dep + " · " + f.info, 13, MUTE, 0), topMargin(dp(2)));
        c.addView(left, new LinearLayout.LayoutParams(0, WRAP, 1f));

        LinearLayout right = vbox();
        right.setGravity(Gravity.END);
        right.addView(tv(money(f.price), 21, INK, 3));
        TextView u = tv("por pessoa,\ncada trecho", 12, MUTE, 0);
        u.setGravity(Gravity.END);
        right.addView(u);
        c.addView(right, margins(lp(WRAP, WRAP), dp(10), 0, 0, 0));

        c.setOnClickListener(v -> { fl = idx; render(); });
        return c;
    }

    private View stayCard(Data.Dest d, final int idx, int n) {
        Data.Stay s = d.stays[idx];
        boolean sel = idx == st;
        final String key = d.id + idx;
        boolean fav = favs.contains(key);

        LinearLayout c = vbox();
        c.setPadding(dp(12), dp(12), dp(12), dp(14));
        c.setBackground(ripple(round(WHITE, 18, 2, sel ? CORAL : LINE), 0x220F3D3E));
        c.setClickable(true);

        FrameLayout thumb = new FrameLayout(this);
        thumb.setBackground(round(SOFT, 12, 0, 0));
        thumb.setClipToOutline(true);
        thumb.addView(new StayArtView(this, d.type, s.kind), new FrameLayout.LayoutParams(MATCH, MATCH));
        TextView heart = tv(fav ? "♥︎" : "♡︎", 20, fav ? CORAL : INK, 2);
        heart.setGravity(Gravity.CENTER);
        heart.setBackground(ripple(ovalDrawable(0xE6FFFFFF), 0x33FF6243));
        heart.setContentDescription(fav ? "Remover dos favoritos" : "Salvar nos favoritos");
        heart.setClickable(true);
        heart.setOnClickListener(v -> toggleFav(key));
        FrameLayout.LayoutParams hl = new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.TOP | Gravity.END);
        hl.setMargins(0, dp(8), dp(8), 0);
        thumb.addView(heart, hl);
        c.addView(thumb, lp(MATCH, dp(120)));

        c.addView(pill(s.kind, sel), margins(lp(WRAP, WRAP), 0, dp(10), 0, 0));
        c.addView(tv(s.name, 17, INK, 2), topMargin(dp(4)));
        c.addView(tv("★ " + String.format(BR, "%.1f", s.rate) + "  ·  " + s.info, 13, INK, 1), topMargin(dp(2)));

        LinearLayout priceRow = hbox();
        priceRow.setGravity(Gravity.BOTTOM);
        priceRow.addView(tv(money(s.price), 21, INK, 3));
        priceRow.addView(tv(" /noite" + ("Casa inteira".equals(s.kind) ? "" : " · quarto"), 13, MUTE, 0),
                margins(lp(WRAP, WRAP), 0, 0, 0, dp(3)));
        c.addView(priceRow, topMargin(dp(6)));
        c.addView(tv(money(stayCost(idx)) + " por " + n + " " + (n > 1 ? "noites" : "noite"), 13, MUTE, 0));

        c.setOnClickListener(v -> { st = idx; render(); });
        return c;
    }

    private View checkRow(String emoji, int emojiBg, String title, String sub, String price,
                          boolean checked, View.OnClickListener click) {
        LinearLayout r = hbox();
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(12), dp(10), dp(6), dp(10));
        r.setBackground(ripple(round(checked ? SEL : WHITE, 16, 2, checked ? TEAL : LINE), 0x2214A89A));
        r.setClickable(true);

        TextView ic = tv(emoji, 22, INK, 0);
        ic.setGravity(Gravity.CENTER);
        ic.setBackground(round(emojiBg, 12, 0, 0));
        r.addView(ic, sized(dp(46), dp(46), 0, dp(12)));

        LinearLayout mid = vbox();
        mid.addView(tv(title, 15, INK, 2));
        mid.addView(tv(sub, 13, MUTE, 0));
        if (price != null) mid.addView(tv(price, 14, INK, 2), topMargin(dp(2)));
        r.addView(mid, new LinearLayout.LayoutParams(0, WRAP, 1f));

        CheckBox cb = new CheckBox(this);
        cb.setChecked(checked);
        cb.setClickable(false);
        cb.setFocusable(false);
        cb.setButtonTintList(ColorStateList.valueOf(TEAL));
        cb.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        r.addView(cb, lp(WRAP, WRAP));

        r.setContentDescription(title + ", " + (checked ? "selecionado" : "não selecionado"));
        r.setOnClickListener(click);
        return r;
    }

    private View lineRow(String k, String v, int color) {
        LinearLayout r = hbox();
        r.addView(tv(k, 15, color == 0 ? MUTE : color, 0), new LinearLayout.LayoutParams(0, WRAP, 1f));
        r.addView(tv(v, 15, color == 0 ? INK : color, 2), lp(WRAP, WRAP));
        return r;
    }

    // ------------------------------------------------------------------ ações

    private void pickDate(final boolean first) {
        LocalDate curDate = first ? d1 : d2;
        DatePickerDialog dlg = new DatePickerDialog(this, (view, y, m, day) -> {
            LocalDate sel = LocalDate.of(y, m + 1, day);
            if (first) {
                d1 = sel;
                if (!d2.isAfter(d1)) d2 = d1.plusDays(5);
            } else {
                d2 = sel;
            }
            render();
        }, curDate.getYear(), curDate.getMonthValue() - 1, curDate.getDayOfMonth());
        LocalDate min = first ? LocalDate.now() : d1.plusDays(1);
        dlg.getDatePicker().setMinDate(millis(min));
        if (!first) dlg.getDatePicker().setMaxDate(millis(d1.plusDays(30)));
        dlg.show();
    }

    private void showBooking() {
        final String text = summaryText();
        new AlertDialog.Builder(this)
                .setTitle("Pacote pronto para reservar")
                .setMessage("Esta é uma demonstração: nenhuma reserva ou pagamento é feito.\n\n" + text)
                .setPositiveButton("Fechar", null)
                .setNeutralButton("Copiar resumo", (dialog, which) -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Rumo", text));
                        Toast.makeText(this, "Resumo copiado", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private String summaryText() {
        Data.Dest d = cur();
        Calc c = calc();
        Flight f = flights()[fl];
        Data.Stay h = d.stays[st];
        StringBuilder ts = new StringBuilder();
        for (int i : tours) {
            if (ts.length() > 0) ts.append("; ");
            ts.append(d.tours[i].name);
        }
        StringBuilder es = new StringBuilder();
        for (Data.Extra e : Data.EXTRAS) {
            if (!extras.contains(e.id)) continue;
            if (es.length() > 0) es.append("; ");
            es.append(e.name);
        }
        return "Rumo — pacote " + d.name + "\n"
                + Data.ORIGINS[origin].city + " → " + d.name + " · " + fmt(d1) + " a " + fmt(d1.plusDays(c.n))
                + " · " + pax + " viajante(s)\n\n"
                + "Voo: " + f.air + ", " + f.info + "\n"
                + "Hospedagem: " + h.name + " (" + h.kind + "), " + c.n + " noite(s)\n"
                + "Passeios: " + (ts.length() > 0 ? ts : "nenhum") + "\n"
                + "Extras: " + (es.length() > 0 ? es : "nenhum") + "\n\n"
                + "Total: " + money(c.tot) + (c.disc > 0 ? " (economia de " + money(c.disc) + ")" : "") + "\n"
                + "Índice de excelência: " + score() + "/100";
    }

    private void scrollToView(View v) {
        int y = 0;
        View c = v;
        while (c != null && c != content) {
            y += c.getTop();
            c = c.getParent() instanceof View ? (View) c.getParent() : null;
        }
        scroll.smoothScrollTo(0, Math.max(0, y));
    }

    // ------------------------------------------------------------------ utilidades

    private interface IntAction {
        void run(int pos);
    }

    private static AdapterView.OnItemSelectedListener onPick(final IntAction a) {
        return new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                a.run(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };
    }

    private String money(int v) {
        return money.format(v);
    }

    private static String fmt(LocalDate d) {
        return d.format(F_DAY).replace(".", "");
    }

    private static String wd(LocalDate d) {
        return d.format(F_WEEK).replace(".", "");
    }

    private static long millis(LocalDate d) {
        return d.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private LinearLayout vbox() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout hbox() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        return l;
    }

    /** weight: 0 normal, 1 médio, 2 negrito, 3 extra negrito. */
    private TextView tv(String text, float sp, int color, int weight) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(sp);
        t.setTextColor(color);
        switch (weight) {
            case 1: t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL)); break;
            case 2: t.setTypeface(Typeface.DEFAULT_BOLD); break;
            case 3: t.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL)); break;
            default: break;
        }
        return t;
    }

    private TextView button(String text, int bg, int fg, float sp) {
        TextView b = tv(text, sp, fg, 3);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(18), 0, dp(18), 0);
        b.setBackground(ripple(round(bg, 12, 0, 0), 0x33FFFFFF));
        b.setClickable(true);
        b.setFocusable(true);
        return b;
    }

    private TextView pill(String text, boolean sel) {
        TextView p = tv(text, 11, sel ? WHITE : TEAL, 2);
        p.setBackground(round(sel ? CORAL : SOFT, 99, 0, 0));
        p.setPadding(dp(10), dp(3), dp(10), dp(3));
        return p;
    }

    private Spinner spinner(String[] items, int selected) {
        Spinner s = new Spinner(this, Spinner.MODE_DROPDOWN);
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(a);
        s.setSelection(clamp(selected, 0, items.length - 1), false);
        return s;
    }

    private TextView dateField() {
        TextView t = tv("", 16, INK, 0);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(12), 0, dp(12), 0);
        t.setCompoundDrawablePadding(dp(6));
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(0x220F3D3E), null, new ColorDrawable(Color.WHITE)));
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    private View field(String label, View input) {
        LinearLayout f = vbox();
        TextView l = tv(label, 12, MUTE, 2);
        l.setPadding(dp(4), 0, 0, dp(4));
        f.addView(l);
        FrameLayout box = new FrameLayout(this);
        box.setBackground(round(SOFT, 12, 1, LINE));
        box.setClipToOutline(true);
        box.addView(input, new FrameLayout.LayoutParams(MATCH, dp(48)));
        f.addView(box, lp(MATCH, WRAP));
        return f;
    }

    private LinearLayout pair(View a, View b) {
        LinearLayout r = hbox();
        LinearLayout.LayoutParams la = new LinearLayout.LayoutParams(0, WRAP, 1f);
        la.setMarginEnd(dp(10));
        r.addView(a, la);
        r.addView(b, new LinearLayout.LayoutParams(0, WRAP, 1f));
        return r;
    }

    private LinearLayout section(String step, String title, TextView note, LinearLayout box) {
        LinearLayout sec = vbox();
        sec.setPadding(dp(16), dp(26), dp(16), 0);
        LinearLayout h = hbox();
        h.setGravity(Gravity.CENTER_VERTICAL);
        if (step != null) {
            TextView n = tv(step, 13, WHITE, 2);
            n.setGravity(Gravity.CENTER);
            n.setBackground(oval(DEEP));
            h.addView(n, sized(dp(28), dp(28), 0, dp(10)));
        }
        h.addView(tv(title, 22, INK, 3), new LinearLayout.LayoutParams(0, WRAP, 1f));
        sec.addView(h, lp(MATCH, WRAP));
        if (note != null) sec.addView(note, topMargin(dp(4)));
        sec.addView(box, margins(lp(MATCH, WRAP), 0, dp(12), 0, 0));
        return sec;
    }

    private View dash() {
        View v = new View(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.LINE);
        g.setStroke(dp(2), 0x66FFFFFF, dp(6), dp(5));
        v.setBackground(g);
        v.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        return v;
    }

    private GradientDrawable round(int fill, float radiusDp, int strokeDp, int strokeColor) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) g.setStroke(dp(strokeDp), strokeColor);
        return g;
    }

    private GradientDrawable ovalDrawable(int fill) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(fill);
        return g;
    }

    private Drawable oval(int fill) {
        return ovalDrawable(fill);
    }

    private static Drawable ripple(Drawable content, int color) {
        return new RippleDrawable(ColorStateList.valueOf(color), content, null);
    }

    private static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private static LinearLayout.LayoutParams margins(LinearLayout.LayoutParams p, int l, int t, int r, int b) {
        p.setMargins(l, t, r, b);
        return p;
    }

    private static LinearLayout.LayoutParams topMargin(int t) {
        return margins(lp(MATCH, WRAP), 0, t, 0, 0);
    }

    private static LinearLayout.LayoutParams sized(int w, int h, int start, int end) {
        LinearLayout.LayoutParams p = lp(w, h);
        p.setMarginStart(start);
        p.setMarginEnd(end);
        return p;
    }
}
