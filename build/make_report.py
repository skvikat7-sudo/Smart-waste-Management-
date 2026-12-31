from reportlab.pdfgen import canvas
from reportlab.lib.pagesizes import A4
from reportlab.lib.colors import HexColor, white
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import Paragraph
from reportlab.lib.styles import ParagraphStyle
from pathlib import Path
from xml.sax.saxutils import escape


root=Path(__file__).resolve().parents[1]
repo='https://github.com/skvikat7-sudo/Smart-waste-Management-'
out=root/'Smart_Waste_Segregation_System_Report.pdf'
pdfmetrics.registerFont(TTFont('Plex', str(root/'resources/fonts/IBMPlexSans_400Regular.ttf')))
pdfmetrics.registerFont(TTFont('PlexBold', str(root/'resources/fonts/IBMPlexSans_700Bold.ttf')))
W,H=A4;c=canvas.Canvas(str(out),pagesize=A4)
c.setTitle('Smart Waste Segregation System | B25CS35')
c.setAuthor('S.K. Vikat and Pavithra S')
ink=HexColor('#1a3026');muted=HexColor('#52635b');line=HexColor('#d8e0d9');pale=HexColor('#f0f5ef');green=HexColor('#1d5f38')
M=40; CW=W-2*M
def tx(x,y,t,size=10,b=False,color=ink):
 c.setFont('PlexBold' if b else 'Plex',size);c.setFillColor(color);c.drawString(x,y,t)
def center(x,y,t,size=10,b=False,color=ink):
 c.setFont('PlexBold' if b else 'Plex',size);c.setFillColor(color);c.drawCentredString(x,y,t)
def para(t,x,y,width=CW,size=11,leading=16,color=ink):
 p=Paragraph(t,ParagraphStyle('p',fontName='Plex',fontSize=size,leading=leading,textColor=color,spaceAfter=0))
 _,hh=p.wrap(width,1000);p.drawOn(c,x,y-hh);return y-hh
def hline(x1,y,x2):c.setStrokeColor(line);c.line(x1,y,x2,y)
def heading(t,y):tx(M,y,t,17,True);return y-15
def header(page, title):
 c.drawImage(str(root/'resources/logos/dbit.jpg'),M+1,H-93,57,66,preserveAspectRatio=True)
 c.drawImage(str(root/'resources/logos/trust.jpg'),W-M-62,H-94,62,60,preserveAspectRatio=True)
 c.setFillColor(HexColor('#111111'))
 for at,face,sz,label in [
  (31,'Times-BoldItalic',11,'Wayanamac Education Trust ®'),
  (48,'Times-Bold',14,'DON BOSCO INSTITUTE OF TECHNOLOGY'),
  (68,'Times-Bold',11,'An Autonomous Institute, Affiliated to VTU, Belagavi'),
  (81,'Times-Bold',11,'Kumbalagodu, Mysore Road, Bengaluru - 560 074'),
  (94,'Times-Roman',10,'Ph: +91-80-28437028 / 29 / 30   www.dbit.co.in  /  www.dbit.edu.in')]:
  c.setFont(face,sz);c.drawCentredString(W/2,H-at,label)
 hline(M,H-107,W-M)
 if page!=1: tx(M,H-135,title,20,True)
 hline(M,37,W-M);tx(M,23,'SMART WASTE SEGREGATION SYSTEM  /  PROBLEM 19',8,False,muted)
 c.setFont('Plex',8);c.setFillColor(muted);c.drawRightString(W-M,23,str(page))
 return H-155
def end():c.showPage()
def box(x,y,w,h,title,body=None):
 c.setFillColor(pale);c.setStrokeColor(line);c.roundRect(x,y-h,w,h,6,fill=1,stroke=1)
 tx(x+12,y-18,title,11,True)
 if body:para(body,x+12,y-29,w-24,10,13)
def tbl(x,y,widths,rows,heights=None):
 for i,row in enumerate(rows):
  hh=heights[i] if heights else 28
  c.setFillColor(ink if i==0 else (pale if i%2 else white))
  c.rect(x,y-hh,sum(widths),hh,fill=1,stroke=0)
  xx=x
  for w,v in zip(widths,row):
   style=ParagraphStyle('cell',fontName='PlexBold' if i==0 else 'Plex',fontSize=9,leading=11,textColor=white if i==0 else ink)
   p=Paragraph(escape(v),style);_,ph=p.wrap(w-16,1000);p.drawOn(c,xx+8,y-(hh+ph)/2);xx+=w
  hline(x,y-hh,x+sum(widths));y-=hh
 return y
def shot(path,y,caption):
 w=CW;h=w*680/1080
 c.drawImage(str(root/path),M,y-h,width=w,height=h,mask='auto')
 c.setStrokeColor(line);c.rect(M,y-h,w,h,fill=0,stroke=1)
 tx(M,y-h-17,caption,9,False,muted);return y-h-30
def code(txt,x,y,w=CW,font=8.6,lead=11.0):
 ls=txt.rstrip().splitlines(); h=lead*len(ls)+20
 c.setFillColor(HexColor('#f5f7f5'));c.setStrokeColor(line);c.roundRect(x,y-h,w,h,5,fill=1,stroke=1)
 c.setFont('Courier',font);c.setFillColor(ink)
 for i,l in enumerate(ls):
  if pdfmetrics.stringWidth(l,'Courier',font)>w-20:
   raise ValueError('code line too long: '+l)
  c.drawString(x+10,y-13-i*lead,l)
 return y-h

# Page 1: institutional report fields
y=header(1,'Mini-project report')
c.setFont('Times-Bold',14);c.setFillColor(HexColor('#111111'))
c.drawCentredString(W/2,H-135,'B25CS35 - Programming with JAVA Mini Project Report')
c.drawCentredString(W/2,H-153,'2026-2027')
tx(M,H-191,'Course Faculty: Dr. Dheeraj D (Dr. Dheeraj Dwarakanath)',9.5,True)
tx(M+278,H-191,'Course: B25CS35 - Programming with JAVA',9.5,True)
tx(M,H-218,'Semester: III Semester, Section A',10,True)
tx(M+278,H-218,'Group Number: __________________',10,True)
y=H-242
labelw=118
half=(CW-labelw)/2
def row(y,label,height,values):
 c.setLineWidth(.75);c.setStrokeColor(HexColor('#263749'))
 c.setFillColor(HexColor('#b6d4f6'));c.rect(M,y-height,labelw,height,fill=1,stroke=1)
 labels=label.split('|')
 for i,l in enumerate(labels):
  center(M+labelw/2,y-height/2+(len(labels)-1)*6-3+i*(-12),l,9.5,True,HexColor('#112846'))
 width=(CW-labelw)/len(values)
 for i,v in enumerate(values):
  x=M+labelw+width*i;c.setStrokeColor(HexColor('#263749'));c.rect(x,y-height,width,height,fill=0,stroke=1)
  if v=='': 
   for k in [23,44,65]:hline(x+12,y-k,x+width-12)
  elif label=='ABSTRACT':para(v,x+12,y-13,width-24,10,14)
  else:center(x+width/2,y-height/2-4,v,13 if len(values)==1 else 10.5,True)
 return y-height
y=row(y,'TITLE OF THE|PROJECT',43,['Smart Waste Segregation System (Problem 19)'])
c.setFillColor(HexColor('#efd0c7'));c.rect(M,y-9,CW,9,fill=1,stroke=1);y-=9
y=row(y,'STUDENT NAMES',31,['S.K. VIKAT','PAVITHRA S'])
y=row(y,'USN',29,['1DB25CS139','1DB25CS118'])
y=row(y,'INDIVIDUAL|CONTRIBUTION',81,['',''])
y=row(y,'ABSTRACT',131,['The system estimates how much of a municipal waste batch can be recovered. Three classes implement WasteProcessor for biodegradable, recyclable and electronic waste. The desktop application and console use the same Java controller to validate the batch ID, category and weight. The selected processor calculates the recoverable weight. Subtracting this value from the total gives the residual weight. InvalidWasteException reports invalid input. The recovery rates are assumptions for this exercise.'])
y=heading('Objectives',y-35)
for n,t in enumerate(['Implement WasteProcessor for the three waste categories.','Calculate recoverable and residual weights in kilograms.','Validate the batch details and test both successful and rejected submissions.'],1):
 y=para(str(n)+'.  '+t,M,y-6,size=10.5,leading=15)
end()

# Page 2: workflow and class model
y=header(2,'Introduction and workflow')
y=para('Waste must be treated differently according to its category. This software exercise simulates the treatment decision and material mass balance. It does not operate a physical segregation machine.',M,y)
y-=17
y=tbl(M,y,[CW*.36,CW*.39,CW*.25],[['Waste category','Treatment method','Recovery'],['BIODEGRADABLE','Composting','60%'],['RECYCLABLE','Recycling','80%'],['ELECTRONIC','Material recovery','40%']])-23
y=heading('Project workflow',y)
# horizontal and descending workflow
x0=M;ww=154; gap=(CW-3*ww)/2
def arr(x1,y1,x2,y2):
 c.setStrokeColor(green);c.setFillColor(green);c.setLineWidth(1.1);c.line(x1,y1,x2,y2)
 import math
 a=math.atan2(y2-y1,x2-x1);p=c.beginPath();p.moveTo(x2,y2)
 for ang in (a+2.64,a-2.64):p.lineTo(x2+6*math.cos(ang),y2+6*math.sin(ang))
 p.close();c.drawPath(p,fill=1,stroke=0)
by=y-10
box(x0,by,ww,56,'1. Read inputs','Batch ID, category, kg')
box(x0+ww+gap,by,ww,56,'2. Validate','ID > 0; 0 < kg ≤ 1000')
box(x0+2*(ww+gap),by,ww,56,'3. Select processor','Interface reference')
arr(x0+ww,by-28,x0+ww+gap,by-28);arr(x0+2*ww+gap,by-28,x0+2*(ww+gap),by-28)
box(x0+2*(ww+gap),by-91,ww,66,'4. Process','Invoke overridden methods')
arr(x0+2*(ww+gap)+ww/2,by-56,x0+2*(ww+gap)+ww/2,by-91)
box(x0+ww+gap,by-91,ww,66,'5. Compute residual','Total - recoverable')
box(x0,by-91,ww,66,'6. Display result','Method, recovery, residual')
arr(x0+2*(ww+gap),by-124,x0+2*ww+gap,by-124);arr(x0+ww+gap,by-124,x0+ww,by-124)
y=by-178
y=para('<b>Invalid input path:</b> During validation, throw InvalidWasteException. The console and GUI catch it and show the message without returning a treatment result.',M,y)
y-=22;y=heading('Algorithm and platform',y)
for t in ['Read the batch ID, waste category and total weight.','Check constraints and category; create the corresponding implementation.','Call processWaste() and getRecoverableWeight() through WasteProcessor.','Calculate residual = total weight - recoverable weight.','Format quantities to two decimal places and display.']:
 y=para('• '+t,M,y-6,size=10,leading=14)
y-=19;y=para('<b>Platform used:</b> Java Swing and Java2D provide the standalone desktop window. The console and desktop share WasteController. The JAR targets Java 8 and was tested with Java 21.',M,y)
end()

# Page 3 UML + packaging
y=header(3,'Object-oriented design')
y=para('The interface specifies <i>what</i> a processor does; the implementing classes specify <i>how</i> recoverable weight is calculated. A single WasteProcessor reference holds the appropriate concrete object at runtime.',M,y)
y-=20
ux=M+CW/2-150
box(ux,y,300,91,'«interface» WasteProcessor','+ processWaste(): String<br/>+ getRecoverableWeight(): double')
top=y-129
for j,(cls,body) in enumerate([('BiodegradableWaste','- weight: double<br/>+ processWaste()<br/>+ getRecoverableWeight()<br/>weight × 0.60'),('RecyclableWaste','- weight: double<br/>+ processWaste()<br/>+ getRecoverableWeight()<br/>weight × 0.80'),('ElectronicWaste','- weight: double<br/>+ processWaste()<br/>+ getRecoverableWeight()<br/>weight × 0.40')]):
 x=M+j*(CW-8)/3;w=(CW-20)/3
 box(x,top,w,110,cls,body)
 # dashed interface realization
 c.setStrokeColor(green);c.setDash(4,2);c.line(x+w/2,top,x+w/2,top+16);c.line(x+w/2,top+16,W/2,top+16);c.line(W/2,top+16,W/2,y-99);c.setDash()
c.setStrokeColor(green);c.setFillColor(white);p=c.beginPath();p.moveTo(W/2,y-91);p.lineTo(W/2-5,y-99);p.lineTo(W/2+5,y-99);p.close();c.drawPath(p,fill=1,stroke=1)
y=top-132
y=heading('Package organization',y)
y=tbl(M,y-8,[CW*.29,CW*.71],[['Package','Classes and responsibility'],['waste.model','WasteProcessor, BiodegradableWaste, RecyclableWaste, ElectronicWaste'],['waste.exception','InvalidWasteException extends Exception'],['waste.controller','WasteController, WasteResult, WasteApp'],['waste.ui','WasteDashboard (Swing controls), Glass (Java2D rendering)']],[28,45,32,32,32])-22
y=heading('Java concepts demonstrated',y)
for text in ['<b>Abstraction:</b> interface exposes behavior independent of implementation.','<b>Encapsulation:</b> private weight fields protect processor data.','<b>Polymorphism:</b> runtime invocation selects the concrete overridden methods.','<b>Exception handling:</b> a checked exception expresses invalid batch input.']:
 y=para(text,M,y-7,size=10,leading=14)
end()

# Page 4 valid result
y=header(4,'Test case 1 - valid batch')
y=shot('previews/Valid_Recyclable.png',y,'Figure 1. The desktop app displays the recovery rate and both weights for batch 101.')
y=heading('Verified console execution',y-8)
y=code('Input: 101 RECYCLABLE 100\n\nProcessing Method: Recycling\nRecoverable Weight: 80.00 kg\nResidual Weight: 20.00 kg',M,y-10,font=10,lead=15)
y-=22;y=para('<b>Explanation:</b> The controller creates RecyclableWaste, invokes its interface methods and computes 100 × 0.80 = 80 kg as recoverable. The remaining mass is 100 - 80 = 20 kg. The GUI displays the same output and the 80/20 split.',M,y)
end()

# Page 5 invalid result
y=header(5,'Test case 2 - invalid batch')
y=shot('previews/Invalid_Weight.png',y,'Figure 2. A negative weight clears the previous result and displays the exception.')
y=heading('Verified console execution',y-8)
y=code('Input: 101 ELECTRONIC -10\n\nInvalidWasteException: Waste weight must be positive.',M,y-10,font=10,lead=15)
y-=22;y=para('<b>Explanation:</b> The controller checks weight before creating a processor. A weight of -10 kg violates the positive-weight constraint, so the checked exception is thrown and caught. No recoverable or residual value is returned.',M,y)
end()

# Page 6 test and rubric
y=header(6,'Verification and evaluation')
y=para('The prebuilt JAR was run against 13 automated console test cases. All 13 matched the expected output exactly. The two mandatory cases are shown on pages 4 and 5.',M,y)
y-=17
y=tbl(M,y,[CW*.39,CW*.44,CW*.17],[['Additional case','Expected outcome','Result'],['Biodegradable: 250 kg','150 kg recovery, 100 kg residual','PASS'],['Electronic: 50 kg','20 kg recovery, 30 kg residual','PASS'],['1,000 kg','Accepted at upper limit','PASS'],['1,000.01 kg','Reject: exceeds upper limit','PASS'],['Zero weight','Reject: weight must be positive','PASS'],['Zero / negative ID (2 cases)','Reject: ID must be positive','PASS'],['Unknown category','Reject: invalid category','PASS'],['Nonnumeric and NaN (2 cases)','Reject malformed / nonfinite value','PASS'],['12.5 kg, lower-case category','7.50 kg recovered, 5.00 kg residual','PASS']],[26]+[22]*9)-21
y=heading('Assessment rubric (25 marks)',y)
y=tbl(M,y-8,[CW*.46,CW*.14,CW*.40],[['Criterion','Marks','Evidence'],['Business logic','3','Correct rates and residual'],['Java / OOP concepts','4','Interface and polymorphism'],['Packages / modularity','2','Four packages'],['Exception handling','2','InvalidWasteException'],['Mandatory test cases','3','Both matched'],['Code readability','1','Clear class responsibilities'],['Project report','10','Workflow, UML and tests'],['Total','25','Faculty assessment']],[25]+[22]*8)-15
tx(M,y-9,'Project code',10,True)
tx(M+73,y-9,repo,10,False,HexColor('#0558B0'))
c.linkURL(repo,(M+70,y-13,M+385,y+4),relative=0)
y-=16
y-=15;y=para('<b>Conclusion:</b> The project satisfies the specified treatment rules, demonstrates interface-based runtime polymorphism and protects processing from invalid inputs. The results are a software simulation using assumed recovery rates.',M,y,size=10,leading=13)
end()

# page 7 Core source
y=header(7,'Core source - interface and classes')
for fn in ['WasteProcessor.java','BiodegradableWaste.java','RecyclableWaste.java','ElectronicWaste.java']:
 tx(M,y,fn,11,True);s=(root/'src/waste/model'/fn).read_text()
 # Compact whitespace only, preserving source statements
 s='\n'.join(line for line in s.splitlines() if line.strip())
 y=code(s,M,y-8,font=8,lead=9.1)-18
end()

# page 8 controller
y=header(8,'Core source - validation and dispatch')
for fn,loc in [('InvalidWasteException.java','exception'),('WasteController.java','controller')]:
 tx(M,y,fn,11,True)
 s=(root/f'src/waste/{loc}'/fn).read_text()
 y=code(s,M,y-8,font=7.8,lead=10)-22
y=para('The complete console entry point, result class, GUI implementation and build scripts are in the accompanying source project.',M,y,size=10,leading=14)
end()
y=header(9,'Core source - result and entry point')
for fn in ['WasteResult.java','WasteApp.java']:
 tx(M,y,fn,11,True)
 s=(root/'src/waste/controller'/fn).read_text()
 y=code(s,M,y-8,font=7.9,lead=9.6)-20
end()
c.save()
print(out)
