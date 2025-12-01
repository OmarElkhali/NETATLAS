package com.netatlas.model;

/**
 * Classe représentant un lien vers une page web (type de ressource)
 */
public class LienWeb extends Ressource {
    private String url;

    public LienWeb() {
        super();
    }

    public LienWeb(String nom, String url) {
        super(nom);
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    @Override
    public String getType() {
        return "LIEN_WEB";
    }

    @Override
    public String toString() {
        return "LienWeb{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
}
