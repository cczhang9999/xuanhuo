package com.yabo.util;

import org.activiti.engine.impl.persistence.entity.VariableInstance;
import org.activiti.engine.impl.persistence.entity.VariableInstanceEntity;
import org.activiti.engine.impl.variable.BooleanType;
import org.activiti.engine.impl.variable.StringType;

public class EmailHtmlUtil {
	public static StringBuilder oneCell(StringBuilder strBuild, String content) {
		strBuild.append("<tr>");
		strBuild.append("<td colspan=\"4\" style=\"padding:10px;text-align:center;\">");
		strBuild.append(content);
        strBuild.append("</td></tr>");
		return strBuild;
	}
	
	public static StringBuilder oneRedCell(StringBuilder strBuild, String content) {
		strBuild.append("<tr>");
		strBuild.append("<td colspan=\"4\" style=\"padding:10px;text-align:center;color:red;\">");
		strBuild.append(content);
        strBuild.append("</td></tr>");
		return strBuild;
	}
	
	public static StringBuilder twoCell(StringBuilder strBuild, String title, String content) {
		strBuild.append("<tr>");
		strBuild.append("<td style=\"padding:10px;\">");
		strBuild.append(title);
		strBuild.append("</td>");
		strBuild.append("<td colspan=\"3\" style=\"padding:10px\">");
		strBuild.append(content);
		strBuild.append("</td>");
		strBuild.append("</tr>");
		return strBuild;
	}
	
	public static StringBuilder twoCell(StringBuilder strBuild, String title, VariableInstance instance) {
		strBuild.append("<tr>");
		strBuild.append("<td style=\"padding:10px;\">");
		strBuild.append(title);
		strBuild.append("</td>");
		strBuild.append("<td colspan=\"3\" style=\"padding:10px\">");
		strBuild.append(getText(instance));
		strBuild.append("</td>");
		strBuild.append("</tr>");
		return strBuild;
	}
	
	public static StringBuilder fourCell(StringBuilder strBuild, String title, String content, String tit, String cont) {
		strBuild.append("<tr>");
		strBuild.append("<td style=\"width:25%;padding:10px\">");
		strBuild.append(title);
		strBuild.append("</td>");
		strBuild.append("<td style=\"width:15%;padding:10px\">");
		strBuild.append(content);
		strBuild.append("</td>");
		strBuild.append("<td style=\"padding:10px\">");
		strBuild.append(tit);
		strBuild.append("</td>");
		strBuild.append("<td style=\"width:20%;padding:10px\">");
		strBuild.append(cont);
		strBuild.append("</td>");
		strBuild.append("</tr>");
		return strBuild;
	}
	
	public static StringBuilder fourCell(StringBuilder strBuild, String title, VariableInstance instance, String tit, VariableInstance inst) {
		strBuild.append("<tr>");
		strBuild.append("<td style=\"width:25%;padding:10px\">");
		strBuild.append(title);
		strBuild.append("</td>");
		strBuild.append("<td style=\"width:15%;padding:10px\">");
		strBuild.append(getText(instance));
		strBuild.append("</td>");
		strBuild.append("<td style=\"padding:10px\">");
		strBuild.append(tit);
		strBuild.append("</td>");
		strBuild.append("<td style=\"width:20%;padding:10px\">");
		strBuild.append(getText(inst));
		strBuild.append("</td>");
		strBuild.append("</tr>");
		return strBuild;
	}
	
	private static String getText(VariableInstance instance) {
		if(instance!=null) {
			VariableInstanceEntity var = (VariableInstanceEntity)instance;
			if(var.getType() instanceof StringType && !"null".equals(var.getTextValue())) {
				return var.getTextValue();
			}else if("null".equals(var.getTextValue())){
				return "";
			} if(var.getType() instanceof BooleanType){
				if(var.getLongValue()==1L) {
					return "是";
				}else {
					return "否";
				}
			}
		}
		return "";
	}
}
