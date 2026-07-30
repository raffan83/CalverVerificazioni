package it.calverDesktopVER.exe;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.net.URL;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import it.calverDesktopVER.bo.GestioneRegistro;
import it.calverDesktopVER.bo.VersionHTTPBO;
import it.calverDesktopVER.gui.FirstAccess;
import it.calverDesktopVER.gui.GeneralGUI;
import it.calverDesktopVER.gui.InitSplash;
import it.calverDesktopVER.gui.PannelloTOP;

public class ExecuteVerificazione {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		try 
		{


			SwingUtilities.invokeLater(new Runnable(){
				public void run() 
				{
					try
					{

						final InitSplash fr= new InitSplash();
						
						final URL iconURL = this.getClass().getResource("/image/logo.png");
						fr.setVisible(true);

						InitSplash.setMessage("Inizzializzazione applicazione...", 0);
						Thread.sleep(50);

						InitSplash.setMessage("Caricamento chiavi di registro...", 1);

						
						
						if(!GestioneRegistro.isConfig()) 
	            		 { 
	            				SwingUtilities.invokeLater(new Runnable(){
	            		            public void run() 
	            		            {
	            		            	try
	            		            	{
	            		            	JFrame f=new FirstAccess();
	            		            	
	            		            	applyExitConfirm(f);
	            		            	
	            		            	
	            		            	
	            		            	ImageIcon img = new ImageIcon(iconURL);
	            		            	f.setIconImage(img.getImage());
	            		      	        
	            		            	
	            		           // 	f.setDefaultCloseOperation(1);
	            		      	        f.setVisible(true);
	            		      	        
	            		      	        }
	            		            	catch(Exception ex)
	            		      	        {
	            						//	GeneralGUI.printException(ex);
	            		      	        	ex.printStackTrace();
	            		      	        }
	            		            }

	            		        });
	            		 }
	            		 else 
	            		{
						InitSplash.setMessage("Creazione interfaccia utente...", 30);

						GeneralGUI g1 = new GeneralGUI();

						//	g1.setResizable(false);

						

						BufferedImage imgB = ImageIO.read(iconURL);

						ImageIcon img = new ImageIcon(imgB);

						g1.setIconImage(img.getImage());

						applyExitConfirm(g1);
						
						g1.setVisible(true);

						InitSplash.setMessage("Avvio Applicazione...", 100);
						Thread.sleep(500);
						fr.dispose();

				  	      Thread th = new Thread(){
			      	    	  
				      	    	 public void run() {
				      	           try {
				      	        	  if(VersionHTTPBO.checkVersion()!=null)
				    	      	      {
				    	      	    	if (!VersionHTTPBO.checkVersion().equals("OK_VER")) 
				    	      	    	{
				    	      	    		JOptionPane.showMessageDialog(null,"Disponibile nuova versione \n"+VersionHTTPBO.checkVersion(),"Aggiornamenti disponibili",JOptionPane.INFORMATION_MESSAGE,new ImageIcon(PannelloTOP.class.getResource("/image/attention.png")));
				    	      	    	} 

				    	      	      }
				      	           } catch(Exception v) {
				      	               System.out.println(v);
				      	           }
				      	       }  
				      	    	  
				      	      };   
				      	    th.start();
					}

					}
					catch(Exception ex)
					{
						//	GeneralGUI.printException(ex);
						ex.printStackTrace();
					}
				}

			});

			
			

		} catch (Exception e) {
			e.printStackTrace();
		}

	}


	private static void applyExitConfirm(final JFrame frame) {
	    frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

	    frame.addWindowListener(new WindowAdapter() {
	        @Override
	        public void windowClosing(WindowEvent e) {

	            int scelta = JOptionPane.showConfirmDialog(
	                    frame,
	                    "Vuoi chiudere l'applicazione?",
	                    "Conferma uscita",
	                    JOptionPane.YES_NO_OPTION,
	                    JOptionPane.QUESTION_MESSAGE
	            );

	            if (scelta == JOptionPane.YES_OPTION) {
	                frame.dispose();
	                System.exit(0); // chiude tutta l'app (utile se ci sono thread attivi)
	            }
	            // NO -> non fa nulla
	        }
	    });
	}
}


