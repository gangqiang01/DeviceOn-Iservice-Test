package org.eclipse.leshan.standalone.servlet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@SuppressWarnings("serial")
public class SessionTestServlet extends HttpServlet
{
    private static final Logger LOG = LoggerFactory.getLogger(SessionTestServlet.class);

    public SessionTestServlet() {}

    @Override
    protected void doGet( HttpServletRequest request,
                          HttpServletResponse response ) throws ServletException,
            IOException
    {
        response.setContentType("text/html");
        response.setStatus(HttpServletResponse.SC_OK);
        response.addHeader("Cache-Control","no-cache");

        HttpSession session = request.getSession();
        String value;
        value = (String)session.getAttribute("greeting");
        LOG.info("value: " + value);

    }

}