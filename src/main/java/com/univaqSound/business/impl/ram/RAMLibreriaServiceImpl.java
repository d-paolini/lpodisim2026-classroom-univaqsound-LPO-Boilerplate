
package com.univaqSound.business.impl.ram;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.univaqSound.business.BranoNonTrovatoException;
import com.univaqSound.business.BusinessException;
import com.univaqSound.business.DuplicatoException;
import com.univaqSound.business.LibreriaService;
import com.univaqSound.domain.Album;
import com.univaqSound.domain.Artista;
import com.univaqSound.domain.ArtistaGruppo;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.GenereMusicale;
import com.univaqSound.domain.Utente;
public class RAMLibreriaServiceImpl implements LibreriaService {

    private Utente utente;

    private List<Artista> artisti;
    private List<Album> album;
    private List<Brano> brani;

    // Sprint 4: prossimo id libero per ogni tipo (un id non viene mai riusato).
    // protected: la versione File li legge e li salva nella prima riga dei file.
    protected int prossimoIdArtista = 1;
    protected int prossimoIdAlbum = 1;
    protected int prossimoIdBrano = 1;

    public RAMLibreriaServiceImpl() {
        this.artisti = new ArrayList<>();
        this.album = new ArrayList<>();
        this.brani = new ArrayList<>();
    }
   //// overloading del costruttore 
    
    public RAMLibreriaServiceImpl(Utente utente) {
        this();

        if (utente == null) {
            throw new IllegalArgumentException("Utente obbligatorio");
        }

        this.utente = utente;
    }

    
    @Override
    public List<Artista> trovaTuttiArtisti() throws BusinessException {
        return new ArrayList<>(artisti);
    }

    @Override
    public List<Album> trovaTuttiAlbum() throws BusinessException {
        return new ArrayList<>(album);
    }

    @Override
    public List<Brano> trovaTuttiBrani() throws BusinessException {
        return new ArrayList<>(brani);
    }

     
    ///////////////////////aggiungi artista 
    @Override
    public void aggiungiArtista(Artista a) throws BusinessException {

        if (a == null) {
            throw new BusinessException("L'artista non può essere nullo");
        }

        if (a.getNomeArte() == null || a.getNomeArte().isBlank()) {
            throw new BusinessException("Il nome d'arte non può essere vuoto");
        }

        if (a.getGenere() == null) {
            throw new BusinessException("Il genere musicale è obbligatorio");
        }

        if (artisti.contains(a)) {
            throw new DuplicatoException("L'artista è già presente nel catalogo");
        }

        artisti.add(a);
        // id nuovo solo se non ce l'ha già (quelli letti dal file lo hanno)
        if (a.getId() == 0) {
            a.setId(prossimoIdArtista++);
        }
    }




    /////////////////////////////////////////aggiungialbum///////////////////////////////////////////////////////////////
    @Override
    public void aggiungiAlbum(Album a) throws BusinessException {

        if (a == null) {
            throw new BusinessException("L'album non può essere nullo");
        }

        // Se è già nel catalogo, non dobbiamo scollegarlo.
        if (album.contains(a)) {
            throw new DuplicatoException(
                "L'album è già presente nel catalogo"
            );
        }

        try {
            if (a.getTitolo() == null || a.getTitolo().isBlank()) {
                throw new BusinessException("Il titolo è obbligatorio");
            }

            if (a.getGenere() == null) {
                throw new BusinessException(
                    "Il genere musicale è obbligatorio"
                );
            }

            int anno = a.getAnnoPubblicazione();
            int annoCorrente = LocalDate.now().getYear();

            if (anno < 1900 || anno > annoCorrente) {
                throw new BusinessException(
                    "L'anno di pubblicazione non è valido"
                );
            }
            // controlli per mezzo di artista 
            Artista artistaAlbum = a.getArtista();

            if (artistaAlbum == null) {
                throw new BusinessException("L'artista è obbligatorio");
            }

            boolean artistaPresente = artisti.stream()
                .anyMatch(artista -> artista == artistaAlbum);

            if (!artistaPresente) {
                throw new BusinessException(
                    "L'artista non è presente nel catalogo"
                );
            }
            //evitiamo duplicazioni stesso artista stesso nome album => album gia inserito 
            boolean albumDuplicato = album.stream()
                .anyMatch(presente ->
                    presente.getArtista() == artistaAlbum
                        && a.getTitolo().equalsIgnoreCase(presente.getTitolo())
                );

            if (albumDuplicato) {
                throw new DuplicatoException(
                    "Questo artista ha già un album con lo stesso titolo"
                );
            }

            album.add(a);
            if (a.getId() == 0) {
                a.setId(prossimoIdAlbum++);
            }

        } catch (BusinessException errore) {
            if (a.getArtista() != null) {
                a.setArtista(null);
            }

            throw errore;
        }

    }

    ////////////////////////////////////////////////aggiungi brano///////////////////////
    /// Controlliamo titolo, durata, genere e album. Non controlliamo il testo perché abbiamo deciso che è facoltativo e può essere null
    @Override
    public void aggiungiBrano(Brano b) throws BusinessException {

        if (b == null) {
            throw new BusinessException("Il brano non può essere nullo");
        }

        // Stesso oggetto  già nel catalogo.
        if (brani.contains(b)) {
            throw new DuplicatoException(
                "Il brano è già presente nel catalogo"
            );
        }

        try {
            if (b.getTitolo() == null || b.getTitolo().isBlank()) {
                throw new BusinessException("Il titolo è obbligatorio");
            }

            if (b.getDurataSecondi() <= 0) {
                throw new BusinessException(
                    "La durata deve essere maggiore di zero"
                );
            }

            if (b.getGenere() == null) {
                throw new BusinessException(
                    "Il genere musicale è obbligatorio"
                );
            }

            Album albumBrano = b.getAlbum();

            if (albumBrano == null) {
                throw new BusinessException("L'album è obbligatorio");
            }

            boolean albumPresente = album.stream()
                .anyMatch(presente -> presente == albumBrano);

            if (!albumPresente) {
                throw new BusinessException(
                    "L'album non è presente nel catalogo"
                );
            }

            boolean branoDuplicato = brani.stream()
                .anyMatch(presente ->
                    presente.getAlbum() == albumBrano
                        && b.getTitolo().equalsIgnoreCase(presente.getTitolo())
                );

            if (branoDuplicato) {
                throw new DuplicatoException(
                    "Nell'album è già presente un brano con questo titolo"
                );
            }

            brani.add(b);
            if (b.getId() == 0) {
                b.setId(prossimoIdBrano++);
            }

        } catch (BusinessException errore) {
            if (b.getAlbum() != null) {
                b.setAlbum(null);
            }

            throw errore;
        }
    }

    //////////////////////////metodo elimina artista 
    /// regole considerate:"un artista non può essere eliminato finché ha album associati 
    // o è componente di un gruppo presente nel catalogo.
    //  In questi casi il servizio segnala il problema con BusinessException."
    @Override
    public void eliminaArtista(Artista a) throws BusinessException {

        if (a == null) {
            throw new BusinessException("L'artista non può essere nullo");
        }

        boolean presente = artisti.stream()
            .anyMatch(artista -> artista == a);

        if (!presente) {
            throw new BusinessException(
                "L'artista non è presente nel catalogo"
            );
        }

        boolean haAlbumNelCatalogo = album.stream()
            .anyMatch(albumPresente -> albumPresente.getArtista() == a);

        if (!a.getAlbum().isEmpty() || haAlbumNelCatalogo) {
            throw new BusinessException(
                "Non puoi eliminare un artista con album associati"
            );
        }

        for (Artista artista : artisti) {
            if (artista instanceof ArtistaGruppo) {
                ArtistaGruppo gruppo = (ArtistaGruppo) artista;

                boolean componentePresente = gruppo.getComponenti().stream()
                    .anyMatch(componente -> componente == a);

                if (componentePresente) {
                    throw new BusinessException(
                        "L'artista è ancora componente di un gruppo"
                    );
                }
            }
        }

        artisti.removeIf(artista -> artista == a);
    }
    /////////////////////7elimina album
    /// non eliminiamo un album finché ha brani associati.
    @Override
    public void eliminaAlbum(Album a) throws BusinessException {

        if (a == null) {
            throw new BusinessException("L'album non può essere nullo");
        }

        boolean presente = album.stream()
            .anyMatch(albumPresente -> albumPresente == a);

        if (!presente) {
            throw new BusinessException(
                "L'album non è presente nel catalogo"
            );
        }

        boolean haBraniNelCatalogo = brani.stream()
            .anyMatch(brano -> brano.getAlbum() == a);

        if (!a.getBrani().isEmpty() || haBraniNelCatalogo) {
            throw new BusinessException(
                "Non puoi eliminare un album con brani associati"
            );
        }

        a.setArtista(null);
        album.removeIf(albumPresente -> albumPresente == a);
    }


    //////////////elimina brano 
    /// stesso ragionamento 
    @Override
    public void eliminaBrano(Brano b) throws BusinessException {

        if (b == null) {
            throw new BusinessException("Il brano non può essere nullo");
        }

        boolean presente = brani.stream()
            .anyMatch(branoPresente -> branoPresente == b);

        if (!presente) {
            throw new BranoNonTrovatoException(
                "Il brano non è presente nel catalogo"
            );
        }

               if (utente == null) {
            throw new BusinessException("Utente non disponibile.");
        }

        boolean inUso = utente.getPlaylist().stream()
            .anyMatch(playlist -> playlist.getBrani().stream()
                .anyMatch(brano -> brano == b));

        if (inUso) {
            throw new BusinessException(
                "Rimuovi il brano da tutte le playlist prima di eliminarlo dal catalogo."
            );
        } 
        // gli ascolti restano nella cronologia, ma senza il brano (deciso con il gruppo)
        utente.getCronologia().scollegaBrano(b);

        b.setAlbum(null);
        brani.removeIf(branoPresente -> branoPresente == b);

    }

        @Override
    public void aggiornaArtista(
            Artista artista,
            String nuovoNomeArte,
            String nuovaBiografia,
            GenereMusicale nuovoGenere
    ) throws BusinessException {

        if (artista == null) {
            throw new BusinessException("L'artista non può essere nullo");
        }

        boolean presente = artisti.stream()
            .anyMatch(artistaPresente -> artistaPresente == artista);

        if (!presente) {
            throw new BusinessException(
                "L'artista non è presente nel catalogo"
            );
        }

        if (nuovoNomeArte == null || nuovoNomeArte.isBlank()) {
            throw new BusinessException(
                "Il nome d'arte non può essere vuoto"
            );
        }

        if (nuovoGenere == null) {
            throw new BusinessException("Il genere musicale è obbligatorio");
        }

        String nomePulito = nuovoNomeArte.trim();

        String biografiaPulita;

        if (nuovaBiografia == null) {
            biografiaPulita = "";
        } else {// trim elimina spazi all iizio e alla fine 
            biografiaPulita = nuovaBiografia.trim();
        }

        boolean duplicato = artisti.stream()
            .anyMatch(altro ->
                altro != artista
                    && nomePulito.equals(altro.getNomeArte())
                    && biografiaPulita.equals(altro.getBiografia())
                    && nuovoGenere == altro.getGenere()
                    && artista.getAlbum().equals(altro.getAlbum())
            );

        if (duplicato) {
            throw new DuplicatoException(
                "Un artista con gli stessi dati è già presente"
            );
        }

        artista.setNomeArte(nomePulito);
        artista.setBiografia(biografiaPulita);
        artista.setGenere(nuovoGenere);
    }

    ///////////////////////7aggiorna album 
    /// 
    @Override
    public void aggiornaAlbum(
            Album album,
            String nuovoTitolo,
            int nuovoAnnoPubblicazione,
            GenereMusicale nuovoGenere,
            String nuovaCopertina
    ) throws BusinessException {

        if (album == null) {
            throw new BusinessException("L'album non può essere nullo");
        }

        boolean presente = this.album.stream()
            .anyMatch(albumPresente -> albumPresente == album);

        if (!presente) {
            throw new BusinessException(
                "L'album non è presente nel catalogo"
            );
        }

        if (nuovoTitolo == null || nuovoTitolo.isBlank()) {
            throw new BusinessException("Il titolo è obbligatorio");
        }

        int annoCorrente = LocalDate.now().getYear();

        if (nuovoAnnoPubblicazione < 1900
                || nuovoAnnoPubblicazione > annoCorrente) {
            throw new BusinessException(
                "L'anno di pubblicazione non è valido"
            );
        }

        if (nuovoGenere == null) {
            throw new BusinessException(
                "Il genere musicale è obbligatorio"
            );
        }

        Artista artistaAlbum = album.getArtista();

        if (artistaAlbum == null) {
            throw new BusinessException(
                "L'album non ha un artista associato"
            );
        }

        boolean artistaPresente = artisti.stream()
            .anyMatch(artista -> artista == artistaAlbum);

        if (!artistaPresente) {
            throw new BusinessException(
                "L'artista non è presente nel catalogo"
            );
        }

        String titoloPulito = nuovoTitolo.trim();

        boolean duplicato = this.album.stream()
            .anyMatch(altro ->
                altro != album
                    && altro.getArtista() == artistaAlbum
                    && titoloPulito.equalsIgnoreCase(altro.getTitolo())
            );

        if (duplicato) {
            throw new DuplicatoException(
                "Questo artista ha già un album con lo stesso titolo"
            );
        }

        album.setTitolo(titoloPulito);
        album.setAnnoPubblicazione(nuovoAnnoPubblicazione);
        album.setGenere(nuovoGenere);
        album.setCopertina(nuovaCopertina);
    }

    @Override
    public void aggiornaBrano(
            Brano brano,
            String nuovoTitolo,
            int nuovaDurataSecondi,
            String nuovoTesto,
            GenereMusicale nuovoGenere
    ) throws BusinessException {

        if (brano == null) {
            throw new BusinessException("Il brano non può essere nullo");
        }

        boolean presente = brani.stream()
            .anyMatch(branoPresente -> branoPresente == brano);

        if (!presente) {
            throw new BranoNonTrovatoException(
                "Il brano non è presente nel catalogo"
            );
        }

        if (nuovoTitolo == null || nuovoTitolo.isBlank()) {
            throw new BusinessException("Il titolo è obbligatorio");
        }

        if (nuovaDurataSecondi <= 0) {
            throw new BusinessException(
                "La durata deve essere maggiore di zero"
            );
        }

        if (nuovoGenere == null) {
            throw new BusinessException(
                "Il genere musicale è obbligatorio"
            );
        }

        Album albumBrano = brano.getAlbum();

        if (albumBrano == null) {
            throw new BusinessException(
                "Il brano non ha un album associato"
            );
        }

        boolean albumPresente = album.stream()
            .anyMatch(albumPresenteNelCatalogo ->
                albumPresenteNelCatalogo == albumBrano
            );

        if (!albumPresente) {
            throw new BusinessException(
                "L'album non è presente nel catalogo"
            );
        }

        String titoloPulito = nuovoTitolo.trim();

        boolean duplicato = brani.stream()
            .anyMatch(altro ->
                altro != brano
                    && altro.getAlbum() == albumBrano
                    && titoloPulito.equalsIgnoreCase(altro.getTitolo())
            );

        if (duplicato) {
            throw new DuplicatoException(
                "Nell'album è già presente un brano con questo titolo"
            );
        }

        brano.setTitolo(titoloPulito);
        brano.setDurataSecondi(nuovaDurataSecondi);
        brano.setTesto(nuovoTesto);
        brano.setGenere(nuovoGenere);
    }



    @Override
        public void aggiungiComponenteGruppo(
                ArtistaGruppo gruppo,
                Artista componente
        ) throws BusinessException {

            if (gruppo == null) {
                throw new BusinessException("Il gruppo non può essere nullo");
            }

            if (componente == null) {
                throw new BusinessException("Il componente non può essere nullo");
            }

            boolean gruppoPresente = artisti.stream()
                .anyMatch(artista -> artista == gruppo);

            if (!gruppoPresente) {
                throw new BusinessException(
                    "Il gruppo non è presente nel catalogo"
                );
            }

            boolean componentePresente = artisti.stream()
                .anyMatch(artista -> artista == componente);

            if (!componentePresente) {
                throw new BusinessException(
                    "Il componente non è presente nel catalogo"
                );
            }

            if (gruppo == componente) {
                throw new BusinessException(
                    "Un gruppo non può contenere sé stesso"
                );
            }

            if (gruppo.getComponenti().contains(componente)) {
                throw new DuplicatoException(
                    "Il componente è già presente nel gruppo"
                );
            }

            try {
                gruppo.aggiungiComponente(componente);
            } catch (IllegalArgumentException errore) {
                throw new BusinessException(errore.getMessage(), errore);
            }
        }


        //////////////////////////rimuovi componente gruppo
        /// richiediamo che il gruppo sia nel catalogo e che il componente sia nel gruppo
            @Override
    public void rimuoviComponenteGruppo(
            ArtistaGruppo gruppo,
            Artista componente
    ) throws BusinessException {

        if (gruppo == null) {
            throw new BusinessException("Il gruppo non può essere nullo");
        }

        if (componente == null) {
            throw new BusinessException("Il componente non può essere nullo");
        }

        boolean gruppoPresente = artisti.stream()
            .anyMatch(artista -> artista == gruppo);

        if (!gruppoPresente) {
            throw new BusinessException(
                "Il gruppo non è presente nel catalogo"
            );
        }

        int posizione = gruppo.getComponenti().indexOf(componente);
        ////////////////minnnchiiaaa importante picciotto :"Nel dominio,
        //  rimuoviComponente() usa List.remove(), che rimuove il primo elemento 
        // uguale secondo equals(). Con l’`equals()` 
        // due componenti distinti potrebbero diventare uguali dopo una modifica dei loro dati o album.
        //Per questo verifichiamo che il primo componente uguale trovato sia proprio l’istanza selezionata. Se è un altro oggetto, blocchiamo l’operazione invece di rimuovere quello sbagliato."

        if (posizione == -1) {
            throw new BusinessException(
                "Il componente non è presente nel gruppo"
            );
        }

        Artista primoUguale = gruppo.getComponenti().get(posizione);

        if (primoUguale != componente) {
            throw new BusinessException(
                "È presente un altro componente uguale: "
                    + "impossibile rimuovere quello selezionato"
            );
        }

        gruppo.rimuoviComponente(componente);
    }
}
