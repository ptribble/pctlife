/*
 * SPDX-License-Identifier: CDDL-1.0
 *
 * CDDL HEADER START
 *
 * This file and its contents are supplied under the terms of the
 * Common Development and Distribution License ("CDDL"), version 1.0.
 * You may only use this file in accordance with the terms of version
 * 1.0 of the CDDL.
 *
 * A full copy of the text of the CDDL should have accompanied this
 * source. A copy of the CDDL is also available via the Internet at
 * http://www.illumos.org/license/CDDL.
 *
 * CDDL HEADER END
 *
 * Copyright 2026 Peter Tribble
 *
 */

package uk.co.petertribble.life;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import javax.swing.JFrame;

/**
 * Handle printing a JFrame. This should be added as the ActionListener
 * to a menu item or button that the user selects in order to send the
 * page to a printer.
 */
public final class PctPrinter implements Printable, ActionListener {

    /**
     * The Jframe we're going to print.
     */
    private final JFrame printableFrame;

    /**
     * Create a PctPrinter, that handles printing of the given JFrame.
     *
     * @param frame the JFrame to be printed
     */
    public PctPrinter(final JFrame frame) {
        printableFrame = frame;
    }

    @Override
    public int print(final Graphics g, final PageFormat pf, final int page)
	    throws PrinterException {
	/*
	 * Assume everything fits onto a single page.
	 */
        if (page > 0) {
            return NO_SUCH_PAGE;
        }

        /*
	 * Shift and rescale so the image fits in the image area.
         */
        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(pf.getImageableX(), pf.getImageableY());
	final Dimension d = printableFrame.getSize();
        final double scale = Math.min(pf.getImageableWidth() / d.width,
				      pf.getImageableHeight() / d.height);
	g2d.scale(scale, scale);

        /*
	 * And print everything.
	 */
        printableFrame.printAll(g);

        return PAGE_EXISTS;
    }

    @Override
    public void actionPerformed(final ActionEvent e) {
	/*
	 * This takes a little while, so put up the wait cursor
	 * to show that work is being done.
	 */
	final Cursor csave = printableFrame.getCursor();
	printableFrame.setCursor(
			    Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
	final PrinterJob job = PrinterJob.getPrinterJob();
	job.setPrintable(this);
	if (job.printDialog()) {
	    try {
		job.print();
	    } catch (PrinterException ex) {
		/*
		 * Job failed.
		 */
	    }
	}
	printableFrame.setCursor(csave);
    }
}
