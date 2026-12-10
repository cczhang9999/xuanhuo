package com.yabo.util;

import java.awt.Color;
import java.awt.Paint;
import java.awt.Stroke;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

import org.activiti.bpmn.model.AssociationDirection;
import org.activiti.image.impl.DefaultProcessDiagramCanvas;

public class CustomProcessDiagramCanvas extends DefaultProcessDiagramCanvas {

	protected static Color HIGHLIGHT_COLOR = new Color(103, 194, 58);
	
	
	public CustomProcessDiagramCanvas(int width, int height, int minX, int minY, String imageType) {
		super(width, height, minX, minY, imageType);
		// TODO Auto-generated constructor stub
	}
	
	public CustomProcessDiagramCanvas(int width, int height, int minX, int minY, String imageType,
			String activityFontName, String labelFontName, String annotationFontName, ClassLoader customClassLoader) {
		super(width, height, minX, minY, imageType, activityFontName, labelFontName, annotationFontName, customClassLoader);
		// TODO Auto-generated constructor stub
	}

	public void drawHighLight(int x, int y, int width, int height) {
	    Paint originalPaint = g.getPaint();
	    Stroke originalStroke = g.getStroke();

	    g.setPaint(HIGHLIGHT_COLOR);
	    g.setStroke(THICK_TASK_BORDER_STROKE);

	    RoundRectangle2D rect = new RoundRectangle2D.Double(x, y, width, height, 20, 20);
	    g.draw(rect);

	    g.setPaint(originalPaint);
	    g.setStroke(originalStroke);
	  }
	
	public void drawSequenceflow(int srcX, int srcY, int targetX, int targetY, boolean conditional, boolean highLighted, double scaleFactor) {
	    Paint originalPaint = g.getPaint();
	    if (highLighted)
	      g.setPaint(HIGHLIGHT_COLOR);

	    Line2D.Double line = new Line2D.Double(srcX, srcY, targetX, targetY);
	    g.draw(line);
	    drawArrowHead(line, scaleFactor);

	    if (conditional) {
	      drawConditionalSequenceFlowIndicator(line, scaleFactor);
	    }

	    if (highLighted)
	      g.setPaint(originalPaint);
	  }
	
	
	public void drawConnection(int[] xPoints, int[] yPoints, boolean conditional, boolean isDefault, String connectionType, 
		      AssociationDirection associationDirection, boolean highLighted, double scaleFactor) {
		    
		    Paint originalPaint = g.getPaint();
		    Stroke originalStroke = g.getStroke();

		    g.setPaint(CONNECTION_COLOR);
		    if (connectionType.equals("association")) {
		      g.setStroke(ASSOCIATION_STROKE);
		    } else if (highLighted) {
		      g.setPaint(HIGHLIGHT_COLOR);
		      g.setStroke(HIGHLIGHT_FLOW_STROKE);
		    }

		    for (int i=1; i<xPoints.length; i++) {
		      Integer sourceX = xPoints[i - 1];
		      Integer sourceY = yPoints[i - 1];
		      Integer targetX = xPoints[i];
		      Integer targetY = yPoints[i];
		      Line2D.Double line = new Line2D.Double(sourceX, sourceY, targetX, targetY);
		      g.draw(line);
		    }
		  
		    if (isDefault){
		      Line2D.Double line = new Line2D.Double(xPoints[0], yPoints[0], xPoints[1], yPoints[1]);
		      drawDefaultSequenceFlowIndicator(line, scaleFactor);
		    }

		    if (conditional) {
		      Line2D.Double line = new Line2D.Double(xPoints[0], yPoints[0], xPoints[1], yPoints[1]);
		      drawConditionalSequenceFlowIndicator(line, scaleFactor);
		    }
		  
		    if (associationDirection.equals(AssociationDirection.ONE) || associationDirection.equals(AssociationDirection.BOTH)) {
		      Line2D.Double line = new Line2D.Double(xPoints[xPoints.length-2], yPoints[xPoints.length-2], xPoints[xPoints.length-1], yPoints[xPoints.length-1]);
		      drawArrowHead(line, scaleFactor);
		    }
		    if (associationDirection.equals(AssociationDirection.BOTH)) {
		      Line2D.Double line = new Line2D.Double(xPoints[1], yPoints[1], xPoints[0], yPoints[0]);
		      drawArrowHead(line, scaleFactor);
		    }
		    g.setPaint(originalPaint);
		    g.setStroke(originalStroke);
		  }

		  public void drawSequenceflowWithoutArrow(int srcX, int srcY, int targetX, int targetY, boolean conditional, boolean highLighted, double scaleFactor) {
		    Paint originalPaint = g.getPaint();
		    if (highLighted)
		      g.setPaint(HIGHLIGHT_COLOR);

		    Line2D.Double line = new Line2D.Double(srcX, srcY, targetX, targetY);
		    g.draw(line);

		    if (conditional) {
		      drawConditionalSequenceFlowIndicator(line, scaleFactor);
		    }

		    if (highLighted)
		      g.setPaint(originalPaint);
		  }
}
