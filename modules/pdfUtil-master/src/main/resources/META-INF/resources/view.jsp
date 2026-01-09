<%@ include file="./init.jsp" %>

<liferay-util:html-top>
	<meta name="robots" content="noindex">
</liferay-util:html-top>

<liferay-util:html-top>
	<meta name="robots" content="nofollow">
</liferay-util:html-top>

<liferay-util:html-top>
	<meta name="robots" content="noarchive">
</liferay-util:html-top>

<p>
	<portlet:resourceURL id="/offering/printPDF" var="printPDFResourceURL" />
	<form action="<%=printPDFResourceURL%>" method="post" name="<portlet:namespace />fm" >
		<input name="<portlet:namespace />articleId" type="hidden" value="8964537" />
		<input type="submit" value="<liferay-ui:message key="pdfUtil.printPDF" />"/>
	</form>
</p>