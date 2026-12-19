package it.fina.officina.entity;

public enum StatoLavorazione {

    ARRIVATO("Arrivato"),
    ACCETTATO("Accettato"),
    IN_LAVORAZIONE("In lavorazione"),
    PRONTO("Pronto"),
    RITIRATO("Ritirato");

    private final String etichetta;

    StatoLavorazione(String etichetta) {
        this.etichetta = etichetta;
    }

    public String getEtichetta() {
        return etichetta;
    }

    // Dice qual e' lo stato che viene dopo. Dopo RITIRATO non c'e' niente: restituisce null
    public StatoLavorazione getSuccessivo() {
        if (this == ARRIVATO) {
            return ACCETTATO;
        }
        if (this == ACCETTATO) {
            return IN_LAVORAZIONE;
        }
        if (this == IN_LAVORAZIONE) {
            return PRONTO;
        }
        if (this == PRONTO) {
            return RITIRATO;
        }
        return null;
    }
}
