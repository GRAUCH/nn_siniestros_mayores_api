# Changelog

## [1.0.0] --> 08-08-2023

**Addded**

**Changed**

- Modified the following methods to integrate them with the new National Nederlanded Api definition objects:
  - Class:NNSeniorClaimsApi; method:rejectClaim.
  - Class:DossierActions; method:rejectionClaimAction
  - Class:DossierActions; method:forwardingRejectionClaimAction
  - Class:DossierActions; method:sendRejectionClaim.
  - Class:NNSeniorClaimsApi; method:rejectObject.
  - Class:DossierActions; method:modifyObjectAction
  - Class:DossierActions; method:forwardingModifyObjectAction
  - Class:DossierActions; method:sendRejectObject

**Fixed**

- Fixed the deletion of the error database record when sending data correctly to National Nederlanded.

## [1.0.1] --> 10-10-2023

**Addded**

- NewcoTelemed reservations.
- NewcoTelemed payments added.
- Integration of payments and reservations with the National Nederlanded API.
- SQL files of all database tables.
- Creation of new tables: participants, payments and reservations.
- Modified DatabasUtils class to manage new tables: participants, payments and reservations.
- Service to update crm with status of payments.
- Acceptance evaluation service.
- Process for canceling payments not processed by National Nederlanded after 15 minutes.
- capture of some specific errors to apply specific logic.
- indemnity service.
- integrate endpoint
- Rejection claim end point Integrated in application flow. mapping of claim rejection reason from Nationale Nederlanded to Newco Telemed and vice versa as a file. To be able to set up rejection reason codes and descriptions without having to redeploy the application.
- Previously the initial reservation (Provision) of damage was obtained from Microsoft crm dynamycs and sent to Nationale Nederlanded API, now the initial reservation (Provision) is obtained from Nationale Nederlanded API and updated in Microsoft crm dynamycs.
- If the case has an "Abierto" status and the motive is "Por Compañía," and the insurer's participant's age has been modified in the CRM, the process to change the participant’s age is initiated and the participant information is sent to the Nationale-Nederlanden API.
- When converting CRM participant data to Nationale-Nederlanden API participant data, if the participant's age is under 18, an email is sent to the operator advising that the participant cannot be under 18 years old, and the data should not be sent to the Nationale-Nederlanden API.
  DTVE-219 Invoke second step to reopen a claim:
- Added reopen dossier endpoint of Nationale Nederlanded api
- Added modify request endpoint of Nationale Nederlanded api

**Changed**

- The flow of the "modifyObjectAction" method has changed, before we rejected the old object and then inserted the new object, now we insert the new object before rejecting the old object.
- Changed four specific methods to update records depending on whether we need to update 1, 2 ,3, or 4 fields in the records table by a method that forms the sql dynamyc to update any number of fields
- The user-configurable constants have been moved to the property file
- refactored code to transform
  - The DossierActions class into the DossierAction, ClaimProcess, ObjectProcess and ParticipantProcess classes.
  - Moved of the constants to the Constants class.
- Modified the crm dossier flow so that the actions previously performed in "Estado: Aceptado" and "Razon estado: Revision Administrativa" to "Estado: Abierto" and "Motivo Estado: Por Compañia".
- enhanced e-mail alerts.
- The value of the "reportNo" field of the payment and compensation tables is changed from the table id field to the created sequence "payment_report_no_seq".
- Added validation to ensure that, when the update of a compensation in the CRM fails, the message 'compensation updated successfully' is not sent to the operators.

## [1.0.1] --> 09-10-2024

**Changed**

- Modified the old endpoint ('https://lorca.nnespana.es/external/outer/products/senior/3rdparties/claims/V1/policies/{policyNo}/claims/{claimId}/status') for rejecting a claim with the new one ('https://lorca.nnespana.es/external/outer/products/senior/3rdparties/claims/V1/policies/{policyNo}/claims/{claimId}/requests/{requestNo}/statusreject').

## [1.0.1] --> 11-10-2024

**Changed**

- The functionality for dossier rejection has been changed so that if a dossier is rejected, it is sent to National Nederlanded with the reason 'irregular documentation' and code 1, regardless of the CRM reasons. This means that the CRM only needs a 'rejected' status, and the reason for rejection or any other field entered does not matter.

## [1.0.1] --> 08-11-2024

**Added**

- The functionality for close dossier with Nationale Nederlanded

## [1.0.1] --> 02-12-2024

**Fixed**

- Added the method to change the payment status of indemnities from accepted or canceled to accepted-completed or canceled-completed, as previously the payment method was used and that was not correct.

## [1.0.1] --> 03-12-2024

**Fixed**

- It has been added that when a dossier is reopened, the 'damage sequence' is updated to null because the damage object that was recorded in the dossier before closing and reopening it no longer exists for National Nederlanded, and when trying to create a new damage object, an error occurs when attempting to delete the previous one.
