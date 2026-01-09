# pdfmaster_util

**Licenza:** Questo progetto è rilasciato sotto licenza [GNU Affero General Public License v3 (AGPL-3.0)](https://www.gnu.org/licenses/agpl-3.0.html).

Questo programma è distribuito nella speranza che possa essere utile, ma senza alcuna garanzia

**Codice sorgente:**
Il codice sorgente completo è disponibile in questo repository. Se il software viene eseguito come servizio web, gli utenti possono richiedere il codice sorgente tramite questo repository.

**Contatti:**
Per domande, segnalazioni o richieste di collaborazione, contattare l'autore/manutentore:

- Garante per la protezione dei dati personali
- [https://www.gpdp.it](https://www.gpdp.it)
- servizi.ict@gpdp.it

---

## Descrizione di pdfUtil-master

Il modulo `pdfUtil-master` è un portlet Liferay che permette di generare e scaricare un PDF a partire dal contenuto di un articolo web (JournalArticle) presente su Liferay. Ecco come funziona il flusso principale:

### 1. Interfaccia utente
Nel file [view.jsp](modules/pdfUtil-master/src/main/resources/META-INF/resources/view.jsp), viene mostrato un form con un pulsante "Stampa PDF". Quando l’utente clicca, viene inviata una richiesta resource al comando `/offering/printPDF`.

### 2. Gestione della richiesta resource
La classe [`PrintPDFResourceCommand`](modules/pdfUtil-master/src/main/java/pdfUtil/portlet/PrintPDFResourceCommand.java) intercetta la richiesta.  
Ecco i passaggi principali:
- Recupera l’ID dell’articolo (`articleId`) dal form.
- Recupera l’articolo tramite `JournalArticleLocalServiceUtil`.
- Se l’articolo non è approvato, restituisce un file di errore.
- Se l’articolo è valido:
	- Prepara i dati (titolo, contenuto, logo, ecc.) per il template Freemarker ([template.ftl](modules/pdfUtil-master/src/main/resources/META-INF/resources/freemarker/template.ftl)).
	- Esegue il rendering del template Freemarker, ottenendo HTML.
	- Passa l’HTML a [`iTextUtil.createPDFfromXML`](modules/pdfUtil-master/src/main/java/pdfUtil/portlet/iTextUtil.java), che genera il PDF usando iText.
	- Restituisce il PDF come risposta al browser.

### 3. Generazione PDF
La classe [`iTextUtil`](modules/pdfUtil-master/src/main/java/pdfUtil/portlet/iTextUtil.java) si occupa di:
- Ricevere l’HTML generato dal template.
- Usare iText e XMLWorker per convertire l’HTML in PDF.
- Restituire il PDF come array di byte.

### 4. Configurazione e dipendenze
- Le dipendenze principali sono iText, xmlworker, jsoup e Freemarker ([build.gradle](modules/pdfUtil-master/build.gradle)).
- Il portlet è registrato tramite la classe [`ItextPortlet`](modules/pdfUtil-master/src/main/java/pdfUtil/portlet/ItextPortlet.java).
- Le chiavi di configurazione sono in [`PdfUtilPortletKeys`](modules/pdfUtil-master/src/main/java/pdfUtil/constants/PdfUtilPortletKeys.java).

---

**In sintesi:**  
`pdfUtil-master` permette di scaricare un PDF generato dinamicamente dal contenuto di un articolo Liferay, usando un template Freemarker per l’HTML e iText per la conversione in PDF.  
Per approfondire, guarda le classi [`PrintPDFResourceCommand`](modules/pdfUtil-master/src/main/java/pdfUtil/portlet/PrintPDFResourceCommand.java) e [`iTextUtil`](modules/pdfUtil-master/src/main/java/pdfUtil/portlet/iTextUtil.java).