# README #
1. It is compiled with gradle as a installable distribution
2.  Copy the files in server with 
3. Execute the service


### What is this repository for? ###

* Application to integrate the Newco-Telemed system, created with Microsoft Dynamics with the Nationale Nederlanded API. 
* 0.0.1

### How do I get set up? ###
#### Summary of set up ####

1. It is compiled with gradle as a installable distribution with the following instructions:
    ```
        gradlew installDist
    ```
2. Copy the bin and libs folder created with the previous gradle task to the root folder of the project.
3.  Create a folder, in the bin folder named resources, containing inside it the file nnClaimsMajorApi.properties (the configuration properties of the project) and RejectionCause.json (The configuration file to map the NewcoTewlemed rejection  cause reason to the Nationale Nederlanded rejection  causereason and vice versa).
4. To run the project, execute the shell script with the following command from cmd
    ```
        <name_script>  <package>.<main_class>
    ```
    e.g: from the bin folder

    ```shell
        ./nnsiniestrosmayoresapi com.velogica.batch.nnsiniestrosmayoresapi.NNSiniestrosMayoresApiApp
    ```
#### Configuration ####
```yaml
###### frontal configuration
#Real(produccion)
#frontalPort_address=http\://172.26.0.2\:8003/FrontalServiciosCRM/FrontalService
#user=adminesp
#pass=cf&SCUEHZj7B$d
#Ou=ES
#domain=Scor-Telemed.local

#Preproduccion
frontalPort_address=http\://172.17.0.33\:8003/FrontalServiciosCRM/FrontalService
user=administrador
pass=xY;;#MID!c!572
Ou=ES
domain=Scor-Telemed

###### Microssoft Dynamics crm configuration

#Preproduccion
http_protocol=http://
host=172.17.0.36
port=80
address=/mscrmservices/2007/crmservice.asmx?WSDL
#The user is the same as the user of the frontal service.

##### Interval configuration to split the dates of dossiers request 
interval_value=1
## SECONDS, MINUTES, HOURS
interval_unit=HOURS

###### Company
#Real(produccion)
#cia=1017
#Preproduccion
cia=1031

##### Product
#Real(produccion)
#productCode=424 
#Preproduccion
productCode=SENIOR

##### Application timeout for next execution
sleep_value=5
## SECONDS, MINUTES, HOURS
sleep_unit=SECONDS

##### Email
#host2=172.28.0.181
#host=172.28.0.0
host=172.28.0.181
port=25
to=miguel.pedraz@remarkgroup.com
#to=rafael.yllanaarias@remarkgroup.com
#from=miguel.pedraz@remarkgroup.com
from=administradorbpm@scortelemed.com
cc=
user=customer
password=les+y.#7&*\"/MA

##### PostgreSQL
datasource_driver=org.postgresql.Driver
datasource_url=jdbc:postgresql://172.17.0.112:5432/seniorClaimsNN
datasource_username=admintuw
datasource_password=hwsol2015

##### bearer token 
urlToken=https://login.microsoftonline.com/fed95e69-8d73-43fe-affb-a7d85ede36fb/oauth2/token

grantType=client_credentials
clientId=8fdd5bd0-e143-4f5e-a1d7-8acfd6d04359
clientSecret=fZ7bZR6_DlmE0ZcxEN_1DUb-..No.-SQ0x

#### Webservices
#url_base_NNSeniorClaims=http://localhost:8080/external/outer/products/senior/3rdparties/claims/V1
url_base_NNSeniorClaims=https://lorca.nnespana.es/external/outer/products/senior/3rdparties/claims/V1

#url_base_NNSennior=http://localhost:8080/external/outer/products/senior/3rdparties/V1
url_base_NNSennior=https://lorca.nnespana.es/external/outer/products/senior/3rdparties/V1
 
#suscription_key=339582894c694d2394c02d06a697a3ed
subscription_key=c8ae544ccff04bcf9a6e757ced8a0bee

#api time out time in milliseconds 60000 1 seg
api_time_out_ms=60000

#### Log requests
# to find out if the request logs are active or not
show_request=yes

# path to log files
request_path=/temp/nn-siniestros-mayores-api/

# files names
notifiedClaim=notified_claim
acceptanceClaim=acceptance_claim
rejectClaim=reject_claim
insertObject=insert_object
rejectObject=reject_object
insertParticipant=insert_participant
insertExpenseReserve=insert_reserve
insertExpensePayment=insert_payment
nnApiData=NNApiData
evaluationAcceptance=evaluation_acceptance
#### Subjects of the e-mail message
subject=El expediente

#### Bodies of the e-mail message
#success claims standard messages
notifiedClaimsSuccess= (M1): El siniestro ha sido notificado a Nationale-Nederlanden.
acceptanceClaimsSuccess=(M2): El siniestro ha sido aceptado por Nationale-Nederlanden.
rejectClaimsSuccess=(M3): El siniestro ha sido rechazado por Nationale-Nederlanden.
reopenClaimsSuccess=(M3.1): El siniestro ha sido reabierto por Nationale-Nederlanden.

#failed claims standard messages
notifiedClaimsFailed=(M4): Ha fallado al notificar el siniestro a Nationale-Nederlanden.
acceptanceClaimsFailed=(M5): Ha fallado al aceptar el siniestro por Nationale-Nederlanden. 
rejectClaimsFailed=(M6): Ha fallado al rechazar el siniestro por Nationale-Nederlanden.

#failed claims specials messages
claimAlreadyNotified=(M7): Ha habido un error grave al notificar el dosier a Nationale-Nederlanden, por tanto no se podrá procesar automáticamente.
claimAlreadyAccepted=(M8): , porque ese siniestro ya ha sido aceptado anteriormente.
claimAlreadyRejected=(M9): , porque ese siniestro ya ha sido rechazado anteriormente.

#success objects standard messages
insertObjectSuccess=(M10): El objeto ha sido insertado.
rejectObjectSuccess=(M11): El objeto ha sido rechazado.
modifiedObjectSuccess=(M12): El objeto ha sido modificado.

#failed objects standard messages
insertObjectFailed=(M13): Ha fallado al intentar insertar un objeto.
modifiedObjectFailed=(M14): Ha fallado al intentar modificar el objeto, en el momento de insertar el objeto.
rejectObjectFailed=(M15): Ha fallado al intentar modificar el objeto, en el momento de rechazar el objeto.

#failed objects specials messages
insertObjectWithoutProvision=(M15.1): Ha fallado al insertar un objeto, porque el siniestro no tiene añadida una provisión
modifyObjectWithoutProvision=(M15.2): Ha fallado al modificar un objeto, porque el siniestro no tiene añadida una provisión

#success participant standard messages
insertParticipantSuccess=(M16): El participante ha sido insertado.

#failed participant standard messages
insertParticipantFailed=(M17): Ha fallado al insertar el participante.

#failed participant specials messages
insertParticipantFailedWithoutIban=(M17.1): No se ha procesado el participante porque no tiene el iban.

#success expense standard messages
insertExpenseReserveSuccess=(M18): Se ha realizado la reserva de gasto.
insertExpensePaymentSuccess=(M18.1): Se ha realizado el pago de gasto.

#failed expense standard messages
insertExpenseReserveFailed=(M19): La reserva de gasto no se ha podido realizar.
insertExpensePaymentFailed=(M19.1): El pago de gasto no se ha podido realizar.

#failed claims specials messages
notExistParticipantBeneficiary=(M20): , este cliente no tiene ningún beneficiario como participante en el api senior claims de Nationale-Nederlanden.

#failed dossiers validations
dossierWithoutstCode=(M21): Este expediente no tiene código st.
dossierWithoutDescription=(M22): Este expediente no tiene descripción.
dossierWithoutCieCode=(M23): Este expediente no tiene código CIE.
dossierWithoutOccurrenceDate=(M24): Este expediente no tiene fecha de ocurrencia.
dossierWithoutPolicyNumber=(M25): Este expediente no tiene número de póliza.

#automatic forwarding exceeded
automaticForwardingExceeded=(M26): El reenvío automático de casos que no se ha podido comunicar a Nationale-Nederlanden ha excedido su límite por tanto no se podrá procesar automáticamente este dossier

#success evaluation standard messages
evaluationAcceptanceSuccess=(M27): La evaluación del siniestro ha sido aceptada por Nationale Nederlanded 

#failed evaluation standard messages
evaluationAcceptanceFailed=(M28): La evaluación del siniestro ha sido rechazada por Nationale Nederlanded 

### Participant data Newco Telemed ###
physicalOrLegalPerson=2
role=SUPPLIER
name=Newco
surname=Telemed
nifCif=B72717861
#dummy bank account to be changed to a real one when necessary
bankAccount=ES1401190087767206273785

### Payment reserve data Newco Telemed ###
expenseIdMedico=37
expenseIdAbogado=18
vat=21
# Newco Telemed manId in Nationale-Nederlanden (NO SE SI SE USARA)
payTo=6000194599

### body of the evaluation endpoint ###
evaluationType=MANUAL
#invented
manId=999999999
#payments not processed in minutes
paymentMinutes=15
```
#### Dependencies ####
- **postgresql-jdbc:**
	implementation 'org.postgresql:postgresql:42.6.0'
- **commons-collections4:**
	implementation 'org.apache.commons:commons-collections4'
- **javax.xml.soap-api:**
	implementation 'javax.xml.soap:javax.xml.soap-api'
- **jaxrpc-api:**
	implementation 'javax.xml:jaxrpc-api'
- **javax.mail-api:**
	implementation 'com.sun.mail:javax.mail'
- **axis:**
	implementation 'org.apache.axis:axis'
- **commons-discovery:**
	implementation 'commons-discovery:commons-discovery:0.5'
- **axis-wsdl4j:**
	implementation 'axis:axis-wsdl4j:1.5.1'
- **gson:**
	implementation 'com.google.code.gson:gson:2.10.1'
- **folder with some jars**
#### Plugins ####
- **internal Remark's project: gradle architecture:**	
id 'com.velogica.java-application'
- **internal Remark's project: gradle architecture:**
id 'com.velogica.compilation.java-application-java-8'

#### Database configuration ####
url: 172.17.0.112:5432/seniorClaimsNN
username: admintuw
password: hwsol2015