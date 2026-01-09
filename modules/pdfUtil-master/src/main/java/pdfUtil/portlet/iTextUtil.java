package pdfUtil.portlet;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.ElementListener;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.qrcode.ByteArray;
import com.itextpdf.tool.xml.XMLWorkerHelper;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.List;

import javax.servlet.ServletContext;

/**
 * @author Garante per protezione dei dati personali
 * Copyright (C) 2022 Garante per protezione dei dati personali
 * Questo progetto è rilasciato sotto licenza (AGPL-3.0) (https://www.gnu.org/licenses/agpl-3.0.html)
 * Questo programma è distribuito nella speranza che possa essere utile, ma senza alcuna garanzia
 */

public class iTextUtil {

    public static byte[] createPDFfromXML(OutputStream baos, ServletContext servletContext){
    	InputStream inputStream = new ByteArrayInputStream(((ByteArrayOutputStream) baos).toByteArray());
    	ByteArrayOutputStream outStream= new ByteArrayOutputStream();
    	Document document = new Document(PageSize.A4);
    	
    	PdfWriter writer;
		try {
			writer = PdfWriter.getInstance(document, outStream);
			
			document.open();
			document.addCreator("Garante Privacy PDF");
			document.addAuthor("Garante per la protezione dei dati personali");
			
			//writer.createXmpMetadata();
			
			XMLWorkerHelper.getInstance().parseXHtml(writer, document, inputStream);
		} catch (DocumentException e) {
			LOG.error("Exception creating PDF from HTML");
			e.printStackTrace();
		} catch (IOException e) {
			LOG.error("Exception creating PDF from HTML");
			e.printStackTrace();
		}
        
//        byte[] returnArray = changeProducer(outStream);
        document.close();
        return outStream.toByteArray();
    }
    
    private static final Log LOG = LogFactoryUtil.getLog(iTextUtil.class);
}