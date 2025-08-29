package org.eclipse.leshan.standalone.utils;

import com.google.gson.JsonParser;
import org.apache.commons.io.IOUtils;
import org.eclipse.jetty.http.HttpFields;
import org.eclipse.leshan.core.node.Value;
import org.eclipse.leshan.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.sf.json.JSONObject;


import javax.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

/**
 * @date ：Created in 5/20/19 4:31 PM
 * @description：
 */
public class ParseRequestBody {
    private static final Logger LOG = LoggerFactory.getLogger(ParseRequestBody.class);
    private HttpServletRequest req;
    private Map<String, String> parameters = new HashMap<String, String>();
    // "{id:2, value:n false}"
    private String jsonContent = null;
    public ParseRequestBody(HttpServletRequest req){
        this.req = req;
    }
    public  String getReqBodyValue(String rParameters) throws IOException{
        // query parameter get null
        String contentType = HttpFields.valueParameters(this.req.getContentType(), parameters);
        //get query string ?a=a&b=b
        if(contentType == null){
            String queryString = this.req.getQueryString();
            if(queryString != null|| !queryString.equals("")){
                JSONObject json = splitString(queryString);
                this.jsonContent  = json.toString();
                if(json.containsKey(rParameters)){
                    String value = json.getString(rParameters);
                    if(value != null){
                        value = value.replaceAll("\\+", "%2B");
                        value = URLDecoder.decode(value, "UTF-8");
                    }
                    return value;
                }
            }
        }else if("application/x-www-form-urlencoded".equals(contentType)){
            String value = this.req.getParameter(rParameters);
            if(value != null){
                value = value.replaceAll("\\+", "%2B");
                value = URLDecoder.decode(value, "UTF-8");
            }
            return value;
        }else if("application/json".equals(contentType)){
            if(this.jsonContent == null){
                //The second execution get null
                this.jsonContent = IOUtils.toString(this.req.getInputStream(), parameters.get("charset"));
            }

            try {
                JSONObject content = JSONObject.fromObject(this.jsonContent);
                if(content.has(rParameters)){
                    String value = content.getString(rParameters);
                    if(value != null){
                        value = value.replaceAll("%(?![0-9a-fA-F]{2})", "%25");
                        value = value.replaceAll("\\+", "%2B");
                        value = URLDecoder.decode(value, "UTF-8");
                    }
                    return value;
                }
            }catch (NullPointerException e){
                e.printStackTrace();
                LOG.error(rParameters+" dose not exist in "+ this.jsonContent);
            }catch(Exception e){
                e.printStackTrace();
                LOG.error("[ParseRequestBody]exception: "+e.toString()+ ",JSON:"+ this.jsonContent);
            }
        }else{
            if(req.getMethod().equals("GET")){
                String queryString = this.req.getQueryString();
                if(queryString != null|| !queryString.equals("")){
                    JSONObject json = splitString(queryString);
                    this.jsonContent  = json.toString();
                    if(json.containsKey(rParameters)){
                        String value = json.getString(rParameters);
                        if(value != null){
                            value = value.replaceAll("\\+", "%2B");
                            value = URLDecoder.decode(value, "UTF-8");
                        }
                        return value;
                    }
                }
            }else if(req.getMethod().equals("POST")|| req.getMethod().equals("PUT")){
                if(this.jsonContent == null){
                    //The second execution get null
                    this.jsonContent = IOUtils.toString(this.req.getInputStream(), parameters.get("charset"));
                }

                try {
                    JSONObject content = JSONObject.fromObject(this.jsonContent);
                    if(content.has(rParameters)){
                        String value = content.getString(rParameters);
                        if(value != null){
                            value = value.replaceAll("\\+", "%2B");
                            value = URLDecoder.decode(value, "UTF-8");
                        }
                        return value;
                    }

                }catch (NullPointerException e){
                    e.printStackTrace();
                    LOG.error(rParameters+" dose not exist in "+ this.jsonContent);
                }catch(Exception e){
                    e.printStackTrace();
                    LOG.error("[ParseRequestBody]exception: "+e.toString());
                }
            }
        }

//        LOG.error("[getReqBodyValue]Not support request content type:"+contentType);
        return null;
    }

    public String getBodyValueNoDecode(String rParameters){
        if(req.getMethod().equals("GET")){
            String queryString = this.req.getQueryString();
            if(queryString != null|| !queryString.equals("")){
                JSONObject json = splitString(queryString);
                this.jsonContent  = json.toString();
                if(json.containsKey(rParameters)){
                    String value = json.getString(rParameters);
                    return value;
                }
            }
        }else if(req.getMethod().equals("POST")|| req.getMethod().equals("PUT")){
            try {
                if(this.jsonContent == null){
                    //The second execution get null
                    this.jsonContent = IOUtils.toString(this.req.getInputStream(), parameters.get("charset"));
                }
                JSONObject content = JSONObject.fromObject(this.jsonContent);
                if(content.has(rParameters)){
                    String value = content.getString(rParameters);
                    return value;
                }

            }catch (NullPointerException e){
                e.printStackTrace();
                LOG.error(rParameters+" dose not exist in "+ this.jsonContent);
            }catch(Exception e){
                e.printStackTrace();
                LOG.error("[ParseRequestBody]exception: "+e.toString());
            }
        }
        return null;
    }

    public String getReqJsonContent() throws IOException{
        String contentType = HttpFields.valueParameters(this.req.getContentType(), parameters);
        if(this.jsonContent == null){
            //The second execution get null
            if(contentType == null){
                String queryString = this.req.getQueryString();
                if(!StringUtils.isEmpty(queryString)){
                    JSONObject json = splitString(queryString);
                    this.jsonContent = json.toString();
                }else{
                    return null;
                }
            }else if("application/json".equals(contentType)){
                this.jsonContent = IOUtils.toString(this.req.getInputStream(), parameters.get("charset"));
            }else{
//                LOG.error("[getReqJsonContent]Not support request content type");
                return null;
            }

        }
        if(this.jsonContent != null){
            try{
//                this.jsonContent = this.jsonContent.replaceAll("\\+", "%2B");
                this.jsonContent = URLDecoder.decode(this.jsonContent);
            }catch (Exception e){
                e.printStackTrace();
            }
            return this.jsonContent;
        }
        return null;
    }

    public String getReqJsonContentWithoutDecode() throws IOException{
        String contentType = HttpFields.valueParameters(this.req.getContentType(), parameters);
        if(this.jsonContent == null){
            //The second execution get null
            if(contentType == null){
                String queryString = this.req.getQueryString();
                if(!StringUtils.isEmpty(queryString)){
                    JSONObject json = splitString(queryString);
                    this.jsonContent = json.toString();
                    return this.jsonContent;
                }
            }else if("application/json".equals(contentType)){
                this.jsonContent = IOUtils.toString(this.req.getInputStream(), parameters.get("charset"));
                return this.jsonContent;
            }
        }
        return this.jsonContent;
    }



    public JSONObject splitString(String s) {
        // String s represents ParamAndMacro
        String[] split = s.split("=|\\&");
        int length = split.length;
        JSONObject json = new JSONObject();
        for (int i=0; i<length; i+=2){
            String value = "";
            if(i+1 < length){
                value = split[i+1];
            }
            json.put(split[i], value);
        }
        return json;
    }

}
