package pdfUtil.portlet;

import com.liferay.journal.model.JournalArticle;
import com.liferay.journal.service.JournalArticleLocalServiceUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCResourceCommand;
import com.liferay.portal.kernel.servlet.HttpHeaders;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.HtmlUtil;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.xml.Document;
import com.liferay.portal.kernel.xml.DocumentException;
import com.liferay.portal.kernel.xml.Element;
import com.liferay.portal.kernel.xml.SAXReader;
import com.liferay.portal.kernel.xml.SAXReaderUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.util.HashMap;
import java.util.Map;

import javax.portlet.PortletException;
import javax.portlet.ResourceRequest;
import javax.portlet.ResourceResponse;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Entities.EscapeMode;
import org.jsoup.select.Elements;
import org.osgi.service.component.annotations.Component;

import freemarker.cache.ClassTemplateLoader;
import freemarker.template.Configuration;
import freemarker.template.Template;
import pdfUtil.constants.PdfUtilPortletKeys;

/**
 * @author Garante per protezione dei dati personali
 * Copyright (C) 2022 Garante per protezione dei dati personali
 * Questo progetto è rilasciato sotto licenza (AGPL-3.0) (https://www.gnu.org/licenses/agpl-3.0.html)
 * Questo programma è distribuito nella speranza che possa essere utile, ma senza alcuna garanzia
 */

@Component(
		immediate = true,
		property = { 
				"javax.portlet.name=" + PdfUtilPortletKeys.PdfUtil,
				"mvc.command.name=/offering/printPDF" 
				}, 
		service = MVCResourceCommand.class)
public class PrintPDFResourceCommand implements MVCResourceCommand {
	
	private String templateLocation="/META-INF/resources/freemarker/template.ftl";
	private static String logoLocation="freemarker/company_logo_new.png";
	private static final Log _log = LogFactoryUtil.getLog(PrintPDFResourceCommand.class);

	@Override
	public boolean serveResource(ResourceRequest resourceRequest, ResourceResponse resourceResponse)
			throws PortletException {
		//System.out.println("pdf util serve resource");
		String articleId = ParamUtil.getString(resourceRequest, "articleId");
		Map<String,Object> data=new HashMap<String,Object>();
		
		OutputStream baos=new ByteArrayOutputStream();

		OutputStream outputStream=null;
		try {
			ThemeDisplay themeDisplay = (ThemeDisplay)resourceRequest.getAttribute(
					WebKeys.THEME_DISPLAY);
	        JournalArticle journalArticle = JournalArticleLocalServiceUtil.getLatestArticle(themeDisplay.getScopeGroupId(), articleId);
			
	        if(!journalArticle.isApproved() /* || !journalArticle.isIndexable() */) {
	        	resourceResponse.setContentType("text/plain");
				resourceResponse.addProperty(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + "errore.txt" + "\"");
				outputStream = resourceResponse.getPortletOutputStream();
				String errore = "Contenuto non più disponibile";
				byte[] bytes = errore.getBytes();
				
				resourceResponse.setContentLength(bytes.length);
				outputStream.write(bytes);
				outputStream.flush();
				
	        } else {
	        	String fileName = "GarantePrivacy-" + articleId + "-" + String.valueOf(journalArticle.getVersion()) + ".pdf";
		        resourceResponse.setContentType("application/pdf");
				resourceResponse.addProperty(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");
				
				
				
		        Configuration config = new Configuration();
		        config.setTemplateLoader(new ClassTemplateLoader(getClass(), "/"));
		        
		        
		        HttpServletRequest request = PortalUtil.getHttpServletRequest(resourceRequest);
		        ServletContext servletContext = request.getSession().getServletContext();
		        Template template = config.getTemplate(templateLocation);

		        String localHost = InetAddress.getLocalHost().toString();
		        String[] thisIp = localHost.split("/");
		        //System.out.println("Questo IP è "+thisIp[1]);
				String port = "8080";
		        String server = thisIp[1];
		        String baseUrl = "https://www.gpdp.it";
		        String imageBaseUrl = "http://"+thisIp[1]+":8080";
		        if (request.getServerName().equals("localhost")) {
		        	port = (new Integer(request.getLocalPort())).toString();
			        server = request.getServerName();
			        imageBaseUrl = baseUrl;
		        }
		        
		        String title = null;
		        
		        title = journalArticle.getTitle(themeDisplay.getLocale());
		        String content = getFieldFromXML(journalArticle.getContent(), "Corpo_Documento");
		        content = updateLinks(content, baseUrl, imageBaseUrl);
		        content = cleanChars(content);
		        
		        data.put("basepath", servletContext.getContextPath().toString());
				data.put("port", port);
				data.put("server", server);
				data.put("logo", logoLocation);
				
				content = HtmlUtil.unescape(content);
				if (Validator.isNotNull(title) && Validator.isNotNull(content)) {
					data.put("title", title);
					data.put("content", content);
				} else {
					data.put("title", "Not available content");
					data.put("content", "");
				}
				template.process(data,new OutputStreamWriter(baos));
				
				byte[] bytes=iTextUtil.createPDFfromXML(baos, servletContext);
				byte[] bytes2 = bytes.clone();
				// Metodo per rimuovere il copyright di Itext
				// bytes2 = changeProducer(bytes2);
				
				resourceResponse.setContentLength(bytes2.length);
				outputStream = resourceResponse.getPortletOutputStream();
				outputStream.write(bytes2);
				outputStream.flush();
	        }
		} catch (Exception e) {
			_log.error(e.getMessage());
			return false;
		}
		return true;
	}
	
	private byte[] changeProducer(byte[] barrayPDF)  {
		
		// Stringa per trovare la riga da modificare
		String textToFind ="<</Producer(iText";
		
		// Stringa da modificare nel producer
		// "Producer(iText� 5.5.13 �2000-2018 iText Group NV \(AGPL-version\))"
		// "Producer Garante per la protezione dei dati personali             "
		byte[] textTofindBytes = textToFind.getBytes();
		
		// Stringa che verr� inserita al posto della precedente
		String replacement = " Garante per la protezione dei dati personali             ";
		byte[] replacementBytes = replacement.getBytes();
		
		// posizione in cui verr� sovrascritta la nuova stringa
		int result = Search(barrayPDF, textTofindBytes)+8;
		
        if (result > -1)
        {
        	replace(result, 58, barrayPDF, replacementBytes);
        }
        
        textToFind ="iText-5.5.13";
        textTofindBytes = textToFind.getBytes();
        
		replacement = "            ";
		replacementBytes = replacement.getBytes();
        
		result = Search(barrayPDF, textTofindBytes);
		
        if (result > -1)
        {
        	replace(result, 12, barrayPDF, replacementBytes);
        }
	
		return barrayPDF;
	}
	
	private void replace(int start, int end, byte[] src, byte[]replacementBytes) {
        int j = 0;
        for (int i = start; i < start + end; i++)
        {
            // if we have new bytes, then replace them
            if (i < start + replacementBytes.length)
            {
            	src[i] = replacementBytes[j];
                j++;
            }
            // if not, fill spaces (32)
            else
            {
            	src[i] = 32;
            }
        }
	}
	
	private int Search(byte[] src, byte[] pattern) {
        int c = src.length - pattern.length + 1;
        int j;
        for (int i = 0; i < c; i++)
        {
            if (src[i] != pattern[0]) continue;
            for (j = pattern.length - 1; j >= 1 && src[i + j] == pattern[j]; j--) ;
            if (j == 0) return i;
        }
        return -1;
    }
	
	private String updateLinks (String htmlContent, String baseUrl, String imageBaseUrl) {
		org.jsoup.nodes.Document doc = Jsoup.parse(htmlContent, baseUrl);
		Elements links = doc.getElementsByTag("a");
		for (org.jsoup.nodes.Element link : links) {
		  String absHref = link.absUrl("href");
		  link.attr("href", absHref);
		}
		doc.setBaseUri(imageBaseUrl);
		Elements imgs = doc.getElementsByTag("img");
		for (org.jsoup.nodes.Element img : imgs) {
		  String absSrc = img.absUrl("src");
		  img.attr("src", absSrc);
		}
		doc.outputSettings().syntax(org.jsoup.nodes.Document.OutputSettings.Syntax.xml);  
		return doc.body().html().toString();
	}
	
	private String cleanChars(String content) {
		content = content.replace("&nbsp;", " ");
		return content;
	}
	
	private String getFieldFromXML (String contentXML, String fieldName) {
		String content = null;
		try {
			SAXReader saxReader = SAXReaderUtil.getSAXReader();
	        Document document = saxReader.read(contentXML);
			 Element rootElement = document.getRootElement();
	        for (Element dynamicElement : rootElement.elements()) {
	        	//System.out.println("Name XML element "+dynamicElement.attributeValue("name"));
	        	if (dynamicElement.attributeValue("name").equals(fieldName)) {
	        		content = dynamicElement.element( "dynamic-content").getText();
	        	}
	        }
		} catch (DocumentException e) {
			e.printStackTrace();
		}
        return content;
	}
	
	
}