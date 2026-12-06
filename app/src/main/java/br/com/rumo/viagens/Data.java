package br.com.rumo.viagens;

/** Dados fixos do app: destinos, hospedagens, passeios, origens e extras (todos fictícios). */
final class Data {
    private Data() {}

    static final class Stay {
        final String name, kind, info;
        final int price;
        final double rate;

        Stay(String name, String kind, int price, double rate, String info) {
            this.name = name; this.kind = kind; this.price = price; this.rate = rate; this.info = info;
        }
    }

    static final class Tour {
        final String name, when, icon;
        final int price;

        Tour(String name, int price, String when, String icon) {
            this.name = name; this.price = price; this.when = when; this.icon = icon;
        }
    }

    static final class Dest {
        final String id, name, country, type, code, tag;
        final int fare;
        final double hours;
        final Stay[] stays;
        final Tour[] tours;

        Dest(String id, String name, String country, String type, String code, int fare, double hours,
             String tag, Stay[] stays, Tour[] tours) {
            this.id = id; this.name = name; this.country = country; this.type = type; this.code = code;
            this.fare = fare; this.hours = hours; this.tag = tag; this.stays = stays; this.tours = tours;
        }
    }

    static final class Origin {
        final String code, city;
        final double factor;

        Origin(String code, String city, double factor) {
            this.code = code; this.city = city; this.factor = factor;
        }
    }

    static final class Extra {
        final String id, name, unit, emoji;
        final int price;

        Extra(String id, String name, int price, String unit, String emoji) {
            this.id = id; this.name = name; this.price = price; this.unit = unit; this.emoji = emoji;
        }
    }

    private static Stay s(String name, String kind, int price, double rate, String info) {
        return new Stay(name, kind, price, rate, info);
    }

    private static Tour t(String name, int price, String when, String icon) {
        return new Tour(name, price, when, icon);
    }

    static final Dest[] DESTS = {
        new Dest("rio", "Rio de Janeiro", "Brasil", "praia", "GIG", 540, 1, "Mar, morro e samba num roteiro só.",
            new Stay[]{
                s("Atlântica Copacabana", "Hotel", 690, 4.7, "Café incluso · vista mar"),
                s("Apê pé na areia em Ipanema", "Casa inteira", 520, 4.9, "2 quartos · anfitrião nota 5"),
                s("Casarão Santa Teresa", "Pousada", 880, 4.8, "Piscina · rooftop com vista")},
            new Tour[]{
                t("Cristo Redentor e Pão de Açúcar", 260, "Dia inteiro", "m"),
                t("Trilha do Morro Dois Irmãos", 140, "Manhã", "t"),
                t("Escuna pela Baía de Guanabara", 190, "Tarde", "b"),
                t("Roda de samba na Pedra do Sal", 90, "Noite", "s"),
                t("Voo duplo de asa-delta", 650, "Manhã", "a")}),
        new Dest("fen", "Fernando de Noronha", "Brasil", "praia", "FEN", 1480, 4, "Mergulho, golfinhos e o pôr do sol mais famoso do país.",
            new Stay[]{
                s("Pousada Mar de Dentro", "Pousada", 1350, 4.9, "Café regional · bangalô"),
                s("Casa do Boldró", "Casa inteira", 980, 4.8, "Varanda · cozinha completa"),
                s("Eco Resort Sancho", "Hotel", 2400, 5.0, "Spa · jantar incluso")},
            new Tour[]{
                t("Ilha Tour de buggy", 220, "Dia inteiro", "c"),
                t("Mergulho de batismo", 590, "Manhã", "w"),
                t("Passeio de barco com golfinhos", 260, "Manhã", "b"),
                t("Trilha do Atalaia", 160, "Manhã", "t"),
                t("Pôr do sol no Forte do Boldró", 0, "Fim de tarde", "s")}),
        new Dest("gra", "Gramado", "Brasil", "serra", "POA", 620, 2, "Serra gaúcha, fondue e vinícolas a meia hora.",
            new Stay[]{
                s("Hotel Bavária", "Hotel", 740, 4.7, "Lareira · café colonial"),
                s("Chalé com hidro em Canela", "Casa inteira", 610, 4.9, "Hidromassagem · vista mata"),
                s("Recanto das Hortênsias", "Pousada", 520, 4.6, "Jardim · pet friendly")},
            new Tour[]{
                t("Tour das vinícolas do Vale dos Vinhedos", 310, "Dia inteiro", "v"),
                t("Parque do Caracol e bondinho", 150, "Manhã", "m"),
                t("Noite de fondue com música", 220, "Noite", "s"),
                t("Snowland", 260, "Tarde", "a"),
                t("Trem Maria Fumaça", 280, "Manhã", "c")}),
        new Dest("ssa", "Salvador", "Brasil", "praia", "SSA", 690, 2.5, "Pelourinho, acarajé e praias de água morna.",
            new Stay[]{
                s("Farol da Barra Hotel", "Hotel", 560, 4.6, "Frente ao farol · café"),
                s("Casa colonial no Santo Antônio", "Casa inteira", 450, 4.9, "Terraço com vista da baía"),
                s("Praia do Forte Resort", "Pousada", 1490, 4.8, "All inclusive · piscinas")},
            new Tour[]{
                t("Pelourinho a pé com guia", 120, "Manhã", "m"),
                t("Ilha dos Frades e Itaparica de escuna", 170, "Dia inteiro", "b"),
                t("Projeto Tamar na Praia do Forte", 210, "Dia inteiro", "w"),
                t("Aula de capoeira", 80, "Tarde", "a"),
                t("Jantar baiano com show", 190, "Noite", "s")}),
        new Dest("lis", "Lisboa", "Portugal", "cidade", "LIS", 3950, 10, "Bondinhos, pastéis de nata e fado ao vivo.",
            new Stay[]{
                s("Hotel Miradouro Alfama", "Hotel", 890, 4.7, "Café · terraço sobre o Tejo"),
                s("Apartamento no Chiado", "Casa inteira", 760, 4.8, "Varanda · centro histórico"),
                s("Palácio do Príncipe Real", "Pousada", 1650, 4.9, "Boutique · spa")},
            new Tour[]{
                t("Sintra e Cascais em um dia", 420, "Dia inteiro", "c"),
                t("Belém e pastéis de nata", 150, "Manhã", "m"),
                t("Noite de fado em Alfama", 260, "Noite", "s"),
                t("Elétrico 28 e miradouros", 90, "Tarde", "a"),
                t("Passeio de veleiro no Tejo", 340, "Fim de tarde", "b")}),
        new Dest("bue", "Buenos Aires", "Argentina", "cidade", "EZE", 1690, 3, "Tango, parrilla e vinho de Mendoza.",
            new Stay[]{
                s("Hotel Recoleta Plaza", "Hotel", 620, 4.7, "Café · academia"),
                s("Loft em Palermo Soho", "Casa inteira", 480, 4.9, "Design · perto dos bares"),
                s("Casona San Telmo", "Pousada", 540, 4.6, "Pátio colonial")},
            new Tour[]{
                t("City tour com Caminito", 130, "Manhã", "m"),
                t("Show de tango com jantar", 380, "Noite", "s"),
                t("Delta do Tigre de barco", 240, "Dia inteiro", "b"),
                t("Degustação de vinhos argentinos", 210, "Tarde", "v"),
                t("Bike por Palermo", 110, "Manhã", "a")})
    };

    static final Origin[] ORIGINS = {
        new Origin("GRU", "São Paulo", 1),
        new Origin("CNF", "Belo Horizonte", 1.05),
        new Origin("BSB", "Brasília", 1.08),
        new Origin("CWB", "Curitiba", 1.04),
        new Origin("REC", "Recife", 1.12),
        new Origin("POA", "Porto Alegre", 1.06)
    };

    static final Extra[] EXTRAS = {
        new Extra("tr", "Transfer aeroporto ↔ hospedagem", 180, "por grupo, ida e volta", "🚐"),
        new Extra("se", "Seguro viagem completo", 22, "por pessoa/dia", "🛡️"),
        new Extra("ca", "Carro alugado", 165, "por dia", "🚗")
    };

    static final String[] AIRLINES = {"Brisa Air", "Alíseo Linhas Aéreas", "Cruzeiro Jet"};

    static final String[] STYLE_IDS = {"eco", "mid", "lux"};
    static final String[] STYLE_NAMES = {"Econômico", "Conforto", "Excelência"};

    static String tourEmoji(String k) {
        switch (k) {
            case "m": return "⛰️";
            case "t": return "🥾";
            case "b": return "⛵";
            case "s": return "🎵";
            case "c": return "🚙";
            case "w": return "🌊";
            case "v": return "🍷";
            default: return "✨";
        }
    }

    static int tourColor(String k) {
        switch (k) {
            case "m": return 0xFFFFE3D6;
            case "t": return 0xFFD9F2E6;
            case "b": return 0xFFD7ECFB;
            case "s": return 0xFFEFE1FB;
            case "c": return 0xFFE2E8F0;
            case "w": return 0xFFCCF1F0;
            case "v": return 0xFFF8D7E0;
            default: return 0xFFFFF1C7;
        }
    }
}
