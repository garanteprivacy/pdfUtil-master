package pdfUtil.portlet;


import com.liferay.portal.kernel.portlet.bridges.mvc.MVCPortlet;

import java.io.IOException;

import javax.portlet.Portlet;
import javax.portlet.PortletException;
import javax.portlet.RenderRequest;
import javax.portlet.RenderResponse;

import org.osgi.service.component.annotations.Component;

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
		"com.liferay.portlet.display-category=Garante",
		"com.liferay.portlet.instanceable=false",
		"javax.portlet.display-name=itextPortlet Portlet",
		"javax.portlet.init-param.template-path=/",
		"javax.portlet.init-param.view-template=/view.jsp",
		"javax.portlet.name=" + PdfUtilPortletKeys.PdfUtil,
		"javax.portlet.resource-bundle=content.Language",
		"javax.portlet.security-role-ref=power-user,user"
	},
	service = Portlet.class
)
public class ItextPortlet extends MVCPortlet {
	@Override
	public void doView(
			RenderRequest renderRequest, RenderResponse renderResponse)
		throws IOException, PortletException {
		include(viewTemplate, renderRequest, renderResponse);
	}
}