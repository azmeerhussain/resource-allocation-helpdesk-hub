# ZAP Scanning Report

ZAP by [Checkmarx](https://checkmarx.com/).


## Summary of Alerts

| Risk Level | Number of Alerts |
| --- | --- |
| High | 0 |
| Medium | 0 |
| Low | 1 |
| Informational | 2 |




## Insights

| Level | Reason | Site | Description | Statistic |
| --- | --- | --- | --- | --- |
| Medium | Exceeded High | http://localhost:8082 | Percentage of responses with status code 4xx | 91 % |
| Info | Informational | http://localhost:8082 | Percentage of responses with status code 2xx | 8 % |
| Info | Informational | http://localhost:8082 | Percentage of endpoints with content type application/json | 96 % |
| Info | Informational | http://localhost:8082 | Percentage of endpoints with content type application/vnd.spring-boot.actuator.v3+json | 1 % |
| Info | Informational | http://localhost:8082 | Percentage of endpoints with method DELETE | 7 % |
| Info | Informational | http://localhost:8082 | Percentage of endpoints with method GET | 54 % |
| Info | Informational | http://localhost:8082 | Percentage of endpoints with method POST | 29 % |
| Info | Informational | http://localhost:8082 | Percentage of endpoints with method PUT | 7 % |
| Info | Informational | http://localhost:8082 | Count of total endpoints | 51    |







## Alerts

| Name | Risk Level | Number of Instances |
| --- | --- | --- |
| Cross-Origin-Resource-Policy Header Missing or Invalid | Low | Systemic |
| A Client Error response code was returned by the server | Informational | 55 |
| Non-Storable Content | Informational | Systemic |




## Alert Detail



### [ Cross-Origin-Resource-Policy Header Missing or Invalid ](https://www.zaproxy.org/docs/alerts/90004/)



##### Low (Medium)

### Description

Cross-Origin-Resource-Policy header is an opt-in header designed to counter side-channels attacks like Spectre. Resource should be specifically set as shareable amongst different origins.

* URL: http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a
  * Node Name: `http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a`
  * Method: `DELETE`
  * Parameter: `Cross-Origin-Resource-Policy`
  * Attack: ``
  * Evidence: ``
  * Other Info: ``
* URL: http://localhost:8082/actuator/health
  * Node Name: `http://localhost:8082/actuator/health`
  * Method: `GET`
  * Parameter: `Cross-Origin-Resource-Policy`
  * Attack: ``
  * Evidence: ``
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets%3Fstatus=AVAILABLE&category=LAPTOP&departmentProgram=MET-CS&courseId=CS763-F26&labId=LAB-SEC&q=laptop&page=0&size=20
  * Node Name: `http://localhost:8082/api/v1/assets (category,courseId,departmentProgram,labId,page,q,size,status)`
  * Method: `GET`
  * Parameter: `Cross-Origin-Resource-Policy`
  * Attack: ``
  * Evidence: ``
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/allocations%3FcourseId=CS763-F26&labId=LAB-SEC
  * Node Name: `http://localhost:8082/api/v1/assets/allocations (courseId,labId)`
  * Method: `GET`
  * Parameter: `Cross-Origin-Resource-Policy`
  * Attack: ``
  * Evidence: ``
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets
  * Node Name: `http://localhost:8082/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: `Cross-Origin-Resource-Policy`
  * Attack: ``
  * Evidence: ``
  * Other Info: ``

Instances: Systemic


### Solution

Ensure that the application/web server sets the Cross-Origin-Resource-Policy header appropriately, and that it sets the Cross-Origin-Resource-Policy header to 'same-origin' for all web pages.
'same-site' is considered as less secured and should be avoided.
If resources must be shared, set the header to 'cross-origin'.
If possible, ensure that the end user uses a standards-compliant and modern web browser that supports the Cross-Origin-Resource-Policy header (https://caniuse.com/mdn-http_headers_cross-origin-resource-policy).

### Reference


* [ https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Cross-Origin-Embedder-Policy ](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Cross-Origin-Embedder-Policy)


#### CWE Id: [ 693 ](https://cwe.mitre.org/data/definitions/693.html)


#### WASC Id: 14

#### Source ID: 3

### [ A Client Error response code was returned by the server ](https://www.zaproxy.org/docs/alerts/100000/)



##### Informational (High)

### Description

A response code of 404 was returned by the server.
This may indicate that the application is failing to handle unexpected input correctly.
Raised by the 'Alert on HTTP Response Code Error' script

* URL: http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/
  * Node Name: `http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/`
  * Method: `DELETE`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002`
  * Method: `DELETE`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/`
  * Method: `DELETE`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082
  * Node Name: `http://localhost:8082`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/
  * Node Name: `http://localhost:8082/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/8711314190254736148
  * Node Name: `http://localhost:8082/8711314190254736148`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/actuator
  * Node Name: `http://localhost:8082/actuator`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/actuator/
  * Node Name: `http://localhost:8082/actuator/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/actuator/6311381653361892848
  * Node Name: `http://localhost:8082/actuator/6311381653361892848`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/actuator/health/
  * Node Name: `http://localhost:8082/actuator/health/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api
  * Node Name: `http://localhost:8082/api`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/
  * Node Name: `http://localhost:8082/api/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/2147357454244810082
  * Node Name: `http://localhost:8082/api/2147357454244810082`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1
  * Node Name: `http://localhost:8082/api/v1`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/
  * Node Name: `http://localhost:8082/api/v1/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/2734244438066143233
  * Node Name: `http://localhost:8082/api/v1/2734244438066143233`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets%3Fstatus=http%253A%252F%252Fwww.google.com%252F&category=LAPTOP&departmentProgram=MET-CS&courseId=CS763-F26&labId=LAB-SEC&q=laptop&page=0&size=20
  * Node Name: `http://localhost:8082/api/v1/assets (category,courseId,departmentProgram,labId,page,q,size,status)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets%3Fstatus=AVAILABLE&category=LAPTOP&departmentProgram=MET-CS&courseId=CS763-F26&labId=LAB-SEC&q=%2500&page=0&size=20
  * Node Name: `http://localhost:8082/api/v1/assets (category,courseId,departmentProgram,labId,page,q,size,status)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `409`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/
  * Node Name: `http://localhost:8082/api/v1/assets/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/
  * Node Name: `http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/6918585830653820033
  * Node Name: `http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/6918585830653820033`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/actuator/health
  * Node Name: `http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/actuator/health`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/1490576429297734147
  * Node Name: `http://localhost:8082/api/v1/assets/1490576429297734147`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/allocations%3FcourseId=http%253A%252F%252Fwww.google.com%252F&labId=LAB-SEC
  * Node Name: `http://localhost:8082/api/v1/assets/allocations (courseId,labId)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/allocations/
  * Node Name: `http://localhost:8082/api/v1/assets/allocations/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets%3Fstatus=http%253A%252F%252Fwww.google.com%252F&courseId=CS763-F26&labId=LAB-SEC&projectName=DAST+run&assetId=07cef930-f628-44ae-afb8-74c16b6c5a2a&page=0&size=20
  * Node Name: `http://localhost:8082/api/v1/assets/tickets (assetId,courseId,labId,page,projectName,size,status)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets%3Fstatus=PENDING&courseId=CS763-F26&labId=LAB-SEC&projectName=%2500&assetId=07cef930-f628-44ae-afb8-74c16b6c5a2a&page=0&size=20
  * Node Name: `http://localhost:8082/api/v1/assets/tickets (assetId,courseId,labId,page,projectName,size,status)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `409`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/3649730646858625219
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/3649730646858625219`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/1330894101484986980
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/1330894101484986980`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets
  * Node Name: `http://localhost:8082/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/
  * Node Name: `http://localhost:8082/api/v1/assets/ ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/return
  * Node Name: `http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/return ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/return
  * Node Name: `http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/return ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/return/
  * Node Name: `http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/return/ ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets
  * Node Name: `http://localhost:8082/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/ ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/allocate
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/allocate ()({allocatedBy})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/allocate
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/allocate ()({allocatedBy})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/allocate/
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/allocate/ ()({allocatedBy})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/computeMetadata/v1/
  * Node Name: `http://localhost:8082/computeMetadata/v1/ ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/latest/meta-data/
  * Node Name: `http://localhost:8082/latest/meta-data/ ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/metadata/instance
  * Node Name: `http://localhost:8082/metadata/instance ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/metadata/v1
  * Node Name: `http://localhost:8082/metadata/v1 ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/opc/v1/instance/
  * Node Name: `http://localhost:8082/opc/v1/instance/ ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/opc/v2/instance/
  * Node Name: `http://localhost:8082/opc/v2/instance/ ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/openstack/latest/meta_data.json
  * Node Name: `http://localhost:8082/openstack/latest/meta_data.json ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a
  * Node Name: `http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a
  * Node Name: `http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/
  * Node Name: `http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a/ ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002 ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002 ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/
  * Node Name: `http://localhost:8082/api/v1/assets/tickets/00000000-0000-0000-0000-000000000002/ ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `403`
  * Other Info: ``


Instances: 55

### Solution



### Reference



#### CWE Id: [ 388 ](https://cwe.mitre.org/data/definitions/388.html)


#### WASC Id: 20

#### Source ID: 4

### [ Non-Storable Content ](https://www.zaproxy.org/docs/alerts/10049/)



##### Informational (Medium)

### Description

The response contents are not storable by caching components such as proxy servers. If the response does not contain sensitive, personal or user-specific information, it may benefit from being stored and cached, to improve performance.

* URL: http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a
  * Node Name: `http://localhost:8082/api/v1/assets/07cef930-f628-44ae-afb8-74c16b6c5a2a`
  * Method: `DELETE`
  * Parameter: ``
  * Attack: ``
  * Evidence: `DELETE `
  * Other Info: ``
* URL: http://localhost:8082/actuator/health
  * Node Name: `http://localhost:8082/actuator/health`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `no-store`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets%3Fstatus=AVAILABLE&category=LAPTOP&departmentProgram=MET-CS&courseId=CS763-F26&labId=LAB-SEC&q=laptop&page=0&size=20
  * Node Name: `http://localhost:8082/api/v1/assets (category,courseId,departmentProgram,labId,page,q,size,status)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `no-store`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets/allocations%3FcourseId=CS763-F26&labId=LAB-SEC
  * Node Name: `http://localhost:8082/api/v1/assets/allocations (courseId,labId)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `no-store`
  * Other Info: ``
* URL: http://localhost:8082/api/v1/assets
  * Node Name: `http://localhost:8082/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `no-store`
  * Other Info: ``

Instances: Systemic


### Solution

The content may be marked as storable by ensuring that the following conditions are satisfied:
The request method must be understood by the cache and defined as being cacheable ("GET", "HEAD", and "POST" are currently defined as cacheable)
The response status code must be understood by the cache (one of the 1XX, 2XX, 3XX, 4XX, or 5XX response classes are generally understood)
The "no-store" cache directive must not appear in the request or response header fields
For caching by "shared" caches such as "proxy" caches, the "private" response directive must not appear in the response
For caching by "shared" caches such as "proxy" caches, the "Authorization" header field must not appear in the request, unless the response explicitly allows it (using one of the "must-revalidate", "public", or "s-maxage" Cache-Control response directives)
In addition to the conditions above, at least one of the following conditions must also be satisfied by the response:
It must contain an "Expires" header field
It must contain a "max-age" response directive
For "shared" caches such as "proxy" caches, it must contain a "s-maxage" response directive
It must contain a "Cache Control Extension" that allows it to be cached
It must have a status code that is defined as cacheable by default (200, 203, 204, 206, 300, 301, 404, 405, 410, 414, 501).

### Reference


* [ https://datatracker.ietf.org/doc/html/rfc7234 ](https://datatracker.ietf.org/doc/html/rfc7234)
* [ https://datatracker.ietf.org/doc/html/rfc7231 ](https://datatracker.ietf.org/doc/html/rfc7231)
* [ https://www.w3.org/Protocols/rfc2616/rfc2616-sec13.html ](https://www.w3.org/Protocols/rfc2616/rfc2616-sec13.html)


#### CWE Id: [ 524 ](https://cwe.mitre.org/data/definitions/524.html)


#### WASC Id: 13

#### Source ID: 3


