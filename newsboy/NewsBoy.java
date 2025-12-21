package newsboy;

import java.awt.*;
import java.awt.image.*;
import java.util.*;
import java.io.*;
import java.text.*;

import myutil.*;
import myutil.Format;

public class NewsBoy extends Panel implements SimApp
{
	TextField Lambda;
	TextField Cost;
	TextField Price;

	NewsBoyCanvas mc;

        public static void main(String[] args) {
                new AppletFrame(new NewsBoy(), 350, 450);
        }

	public void init()
	{
	    setLayout(new FlowLayout(FlowLayout.LEFT));
	    setBackground(Color.white);

	    Lambda  = new TextField("30", 3);
	    Cost    = new TextField("50", 3);
	    Price   = new TextField("75", 3);
	    mc = new NewsBoyCanvas();
	    add(new Label("lambda:")); add(Lambda);
	    add(new Label("cost:")); add(Cost);
	    add(new Label("price:")); add(Price);
	    add(new Button("Simulate"));
	    add(mc);

	    mc.resize(300,300);
	}

	public void start() {
		// No-op for this simulation
	}

        public boolean action(Event evt, Object arg)
        {
                if (arg.equals("Simulate")) {
			double lambda = SL.atof(Lambda.getText());
			double cost   = SL.atof(Cost.getText());
			double price  = SL.atof(Price.getText());
			mc.simulate(lambda, cost, price);
                } else {
                        return super.action(evt, arg);
                }
                return true;
        }

        public boolean handleEvent(Event evt)
        {
                if (evt.id == Event.WINDOW_DESTROY) System.exit(0);
                return super.handleEvent(evt);
        }
}

class NewsBoyCanvas extends Canvas
{
	final double radius = 0.01;

	double lambda, cost, price, frac;
	int maxNum=1, maxFreq, histSize=500;
	int[] count = new int[maxNum+1];
	int[] history = new int[histSize];
	int h;
	int x=0, nless=0, nmore=0;

	public NewsBoyCanvas()
	{
	}

	public void simulate(double Lambda, double Cost, double Price)
	{
		lambda = Lambda;
		cost = Cost;
		price = Price;
		frac = cost/price;
		maxNum = (int)(2*lambda);
		maxFreq = 5*histSize/maxNum;
		count = new int[maxNum+1];
		history = new int[histSize];
		NewsBoy();
	}

	boolean ginited=false;
	void NewsBoy()
	{
		int t, n;
		int demand;
		Graphics g = getGraphics();
	        GL.ginit(g, size().width, size().height, this);
		ginited=true;

		h = 0;
		for (t=0; t<100000; t++) {
			n = t<histSize?t:histSize;
			demand = genPoisson();
			if (t>=histSize) {
				count[history[h]]--;
				if (history[h] < x) {nless--;}
				if (history[h] > x) {nmore--;}
			}
			count[demand]++;
			history[h]=demand;
			if (history[h] < x) {nless++;}
			if (history[h] > x) {nmore++;}

			if (nmore >= frac*n) {
				nless += count[x];
				x++;
				nmore -= count[x];
			}
			if (frac*n > count[x] + nmore) {
				nmore += count[x];
				x--;
				nless -= count[x];
			}

/*
System.out.println("x = "+x
		  +"; sum = "+(nless+count[x]+nmore));
*/

			h++;
			if (h>=histSize) {h = 0;}
			paint(g);
			// repaint();
		}
	}

	int genPoisson()
	{
		int j;
		double sum=0;

		for (j=0; ; j++) {
			sum += Math.log(1/Math.random());
			if (sum > lambda) break;
		}

		if (j>maxNum) {j=maxNum;}

		return j;
	}

	public void paint (Graphics g)
	{
		int j;

		// GL.ginit(g, size().width, size().height, this);
		if (!ginited) {return;}
                GL.ortho2( -1, maxNum+1, -1, maxFreq+2 );

		GL.color(Color.white);
		GL.clear();

		GL.color(Color.black);
		for (j=0; j<maxNum; j++) {
			GL.move2( j, 0.0);
			GL.draw2( j, count[j]);
			if (count[j] >= maxFreq) maxFreq = count[j];
		}

		/* draw horizontal axis */

		GL.move2(0,0); GL.draw2(maxNum,0);

		/* make 'tick' marks every ten */

		GL.color(Color.green);
		for (j=0; j<maxNum; j+=10) {
			GL.move2( j, 0.0);
			GL.draw2( j, 0.2);
		}

		/* highlight order quantity in red */

		GL.color(Color.red);
		GL.move2( x, 0.0 );
		GL.draw2( x, count[x]);

		GL.swapbuffers();
	}
}
