# ZAP Scanning Report

ZAP by [Checkmarx](https://checkmarx.com/).


## Summary of Alerts

| Risk Level | Number of Alerts |
| --- | --- |
| High | 0 |
| Medium | 2 |
| Low | 3 |
| Informational | 3 |




## Insights

| Level | Reason | Site | Description | Statistic |
| --- | --- | --- | --- | --- |
| Medium | Exceeded High | http://localhost:8081 | Percentage of responses with status code 4xx | 58 % |
| Info | Informational | http://localhost:8081 | Percentage of responses with status code 2xx | 39 % |
| Info | Informational | http://localhost:8081 | Percentage of responses with status code 5xx | 1 % |
| Info | Informational | http://localhost:8081 | Percentage of endpoints with content type application/json | 93 % |
| Info | Informational | http://localhost:8081 | Percentage of endpoints with content type application/vnd.spring-boot.actuator.v3+json | 2 % |
| Info | Informational | http://localhost:8081 | Percentage of endpoints with method DELETE | 8 % |
| Info | Informational | http://localhost:8081 | Percentage of endpoints with method GET | 53 % |
| Info | Informational | http://localhost:8081 | Percentage of endpoints with method POST | 30 % |
| Info | Informational | http://localhost:8081 | Percentage of endpoints with method PUT | 8 % |
| Info | Informational | http://localhost:8081 | Count of total endpoints | 49    |







## Alerts

| Name | Risk Level | Number of Instances |
| --- | --- | --- |
| Buffer Overflow | Medium | 11 |
| Format String Error | Medium | 6 |
| A Server Error response code was returned by the server | Low | 4 |
| Cross-Origin-Resource-Policy Header Missing or Invalid | Low | Systemic |
| X-Content-Type-Options Header Missing | Low | Systemic |
| A Client Error response code was returned by the server | Informational | 47 |
| Non-Storable Content | Informational | 5 |
| Storable and Cacheable Content | Informational | Systemic |




## Alert Detail



### [ Buffer Overflow ](https://www.zaproxy.org/docs/alerts/30001/)



##### Medium (Medium)

### Description

Buffer overflow errors are characterized by the overwriting of memory spaces of the background web process, which should have never been modified intentionally or unintentionally. Overwriting values of the IP (Instruction Pointer), BP (Base Pointer) and other registers causes exceptions, segmentation faults, and other process errors to occur. Usually these errors end execution of the application in an unexpected way.

* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: `courseId`
  * Attack: `MgwFvTBcSuCtTZkDPmtGZPjBmJGDhrNtceLIWBTKOdVZXdDsiIdxHVmlUTcxqhSSKfFQcKViBeDGOcHvMyfQoRsohdOHCDwipJWtUblpiPvHcwaqTxyQwEaiiYCpiicKacOucMsXdfqlFvOJkSPbRaEwYelIwfucCmstwySBvEPILtjBONdMXxToYsUZYjUSZVjakPuNaGXtdTjWMViFIBHjcqmEKXgXGtwhxFZTDwddmHefXdLYxkxJnKHrZquNVpJiKDlWZumBdyfkVYjVRwpTwBlROWswBrqHvvfNWTUAGInTGVALqDFELgXgJLGPFhqpoLfYGHfYiqANEwaBNjiGiPgNeZmAHdMkCWPSyydbTDZBMZJieUwMImYBEMDNbTfIumNVdfMOhkGqdqJpEbXFjGbEfbESoKfOlsJUJxxUdxkBEtwJfmiLgJKoVtAsQToXrAjWDqBhZZYWfbtNmUGttpmrLJmWqdSqLgcQEWyMcmGpVFyrSoxAGFpPBSEttklcytffqHrEwtoAGCGdNHvsBKCGjLbMcZxLRvXiLAOcjswNIhNGcoUmZQAdJIVANmFXsfhaSStmGSHNIVWAnyYGfyiOvJMeGnmnradPVCthAAVleBLeYEfIOtpWmKVnDepeUAxwvnuZNplAdDfjdXyrdvAvlKhBslEpQCXDutFCnFRWBVGEIHjvPXDueBGGVeiyVXksOLfbFHxkidqWXkJLeKjbJohUKlYNAnLauJUiMxsnvImpGILxIJQWkcZWLNOVqJxiMERHUvqyDWIMDwkMltjQXNMaIphxstxRnLxdunfjdZwFBlROJSfjiFfrHSeuVbOXTIxuDtMXFWBqrsDOaDeZQCafKIDHeEenudFrqFTkKXTHUBLkpBDUYbeKjBSLBskvfapMdsOIjMtsbJDSDVmuyRoEInGBZUKPoxeGKhNJcsZbeVSlGwLgWYXURDmnclmmFnMtPuEwTLAErjjxEbMUfHNgNPxHTnKeewuCMnlyQRZZpPWNhsFpaOqwZZImtVbExlsJUdCLMthYYSGZkLcQfmVkDRNdFOogOHxweprHeLahOYNxYQmLuOSbfwonLdEwwPGRKkctAGYthkwjIFBYrAWQZtbAtVjLluQrjxSEQraPLUWjtvbCYoXWdatnEAmfcnTsgNsEdyarHqtbuYtqBaTXvOeQsCkxMZQrKOXJLgKERmAOJCLlxatJyntiNMnKUfniCNbrDwynwqFmiKoXpghUmJXOvivhwkpQsxgpNHdpDHlDwHxyAeilglqCkxkEWpJKLKRgwuKSkknGagVWjoFRNUNyhSBCmKEGKQiFpyOxIZZwNhjWTbkrWupsFVOtdTkiPmCtITgiVSZnlAOSosGMCHZSvHEtJHDoRLCFfioUwsawVvMwxcSVDqSINDCdSfZvwImKFaTruPhFqLRhSDBUZBygeToNldqyNMhkFMHMFJxddkUGWyZcKyFwOdfonnqUPkDxHDJkoPyLSsStXHvmIXIYfGnpDqNOJbOoveTDfQKJpEyHEiRHiEBpwukkhLoHZkEyJqnMTncudBkeAnkkKVpurWfojVJEiwISGAKUfktWcEbjdVDroLsgGtWMioBLQTgwbtGiIrUVTRElMqXJdFDZCFxgHojITdVrclNFJAtkWPsnAKUJGpISlDeCkaIWQiVPQEJuCupvtKhGmwfxAFFCdEGHOLgmuaWTBhdWadGnaXvEmckjQkUwHTDwrhCqQGjcGsiEmLvUejGoYSILXopkXkCSrafQDRUpsllOXFIBqaKhSmQqkohxgGkIOworDqGqyOQbmGHhJmNfeIXOfnrLWjBnpGcZdDZxSGtpUxVDltxITZuZxiTGCuoIxAvjAxhZqZInKInXYQoWQNmnuvRyOJljeSDMNueNvbMOQnwBLYsHhltyWnohZGLlwUcgPddiSwJRDOSyAtYncfgMixUlVAxMJuifvUCNOwZtoUcrPKvhJdQfaMeUNFvkclPPbiudRGpDNHVgywBKxQSvVIWGujJCnTvcEDqdiXfojtwEdAiUGgdDtatGYRwSImREmFWyLDByHwOvZbMNArNqvXDWwlNqBhmXcsyvcnSl`
  * Evidence: `Connection: close`
  * Other Info: `Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.`
* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: `departmentProgram`
  * Attack: `htrveqSoNeooVdpFMjDuqRqDfDIJDTRNKoCvGXwsmbWjHiQkuVjlfAsvTAQLNHMxACcIoDugIEkMhFyaZEURTQoKgBEsoCPfSNhgkVUHITjscffWMBoerYemvOWmcFWcJoTTlUFGuMdCkJUcDKrfkALZsclEOFeBgZrgZxiuyMxxCEqXdORdgetbiWdlBklPHMYVfCpibqRFxsOWASwidUSafxTulhGfIlhwbPVICqUoaJttGwLUjDVOhIIlIClshJiPtRBCHgFjTCvPltQYHNpgUtFoDUFCkVDaCudsIObXfAuOAPHqBZZWPxaUKcTOLhGjHKrnrsOSulILasHOlYtnPIKOMRCPSmWHMjoraidaoCxYJRrPtiRGfHtRCHPLbvrEmkbnPaAOwbtDamiLDaGTZtvlSLHKtbeFcKKEyFSPJrrKjoDanBxsiqXjQDLxsRybAqdXbmKvjnRqllgVvAmTypoJsHNCTlJKehnoVBivcLaZiNDrUXyWEVPddcNIpxwcpKEtWuNKMLpnvPIRcYypXCgiDfIBvSfTvqDTVTkShuyAElWCZmgshmpCZsnTrtAxBHRFHPEPrpyZDxBLDKiHPrJkiEUZkSEfYauiUafVcuZGYyDRELQFhFBIeJIytWsYmJJdSyQWWHwyHqBaXiQgDYowItLqODJoetDRpWVRWyGhldHVZKVZthsxcmnQLPHSXvKGUpqNPqrvSHNaEnPHkUFuBmyyCrFMEGSkwhWCwReFVEIwjcbmCrDexPRvcnLGcJqrjyvZUhWNJleNaWmBVwnITesEIWNkZHaYupCDpNEYSLhfPenisQSypckkpixPupllCAVJaXiwtJmXoxweHJdYTgjjBIXvpqXwmnxqbPWydshaibEhIdIZKAWvqZrgBQdWvwVDlNYjhkEnonmMaHfqNlHgBlILQEaQaqvBUFKanrqqcwNigEPbJWjZmLtBYVMqYiYmCqeZCZUIkjslXTMPCpjjWbxupAoLdUHlIJNKgpvhfrWuTHPcvSaQBgCXZwLFcxXOMDmiETlWHsvDcBOrlDmWgMjOcHHYmCugdnhTcDlwCHrieNkJaTctpCovRqdSbRoLvPIJOCpQIhBJjKpInuyipSuZeoAxjERZgxBUAMHaekpDKgpjFcRoOXOtfFpCjuHwUghhoNbHIZZmyUHMEvYliCecRljMojBwxybLSfuSUJGjXxIyOWtHfuOAQAyGeqkOHxkexygVSSdHHxOgGlpvMWRpRvyFlHROPwtDtsnYAQBHPYkqFYRiOGOIrTHgyPMmODIehabPIubyLKPIsrodVvuddbZfPkdmiPRZdBfAnMxAviTsDSUkwOJdtCbWQtqqgUZSqdZSKQwpZIDlienglEvshitrfYyhosJWoPoGeNYJfXRkyAcJIYLAiBVFqgXRBsSfQHJdIwauQecIMoGLWUGhDyGGNWDOAIkGURsepeGeKNVWDHDlIliKWjfnHwNZqGyGOBKOpnFwlItBgKantFrnhNVvlFagdjZMZAmvpeAENYbvpdetIZyleULrQwKmLlxUxMXjcVpHIDRSKUqLUOwbJxYKrGGldubsIJLjUBAeytatgSwrHmmemmwNKrBCQDvESvPAGEGfnAJDkornoJyjEpIIKqnKIBjfWIukFPJxCwVrRyNmXtkZENCmdndnqAmDqbthXyNWQipUjUbWKCDVWEuaBmyAqPlXqMYtlstlcncPPXwMRkEIgRUOxfIYjNUWDIKmmLLJNbNbqpMPSewlcgaRGqrAmTNkAcSIrbWOwQyOaGTtyDDMylbrCPPledyAHpoRKKFyOeLtYaGGFCAPJiagGpZygIIafiwRahmRoQrhNqDyFffjwlGeqkQuLkdtIXhWLQZfJALHrSERQTTgcvpLunOfjaVUFQIiIJCxryjXASQgMETsHQcaEiTcUkuDrBpatiRhpcPlWvytuEjjDBGEQuVVepmPmURcvBBkeUNummXTZYPuoHRMHTBMPReODnpKJGpooExFegwUePPoiUObpuftcBTNSkYgEhrMBAoWvMVdxTQXYytWsqkRkyQXvaLTGGiSlktobVdTDrSKXRGdyGNqTKNryeVv`
  * Evidence: `Connection: close`
  * Other Info: `Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.`
* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: `labId`
  * Attack: `IBYsIQBECgKvfsUgSsKtXIPPwXmVXvgJSYOhAfDjWZpXHymjpZmWhtZPHQPngLPEPcLkdpEnVnfRugYaGxtcSLwgMJCNxqgbFjXvnMYvEmhiJoUqnqKUFVlReDNcBchlKgUQvqbCvvvjeXFgBYGhcKjRqnMfqtVWTxEmkpbakNmvlnLHSHfImTmEZFbAcLabAsoPgIMIrLteqCPFXDQbAyTHDErUMfOslgstdGtnBFELqIfXqogUxYCWHsZWnGClHFfZhhqnTatVMJbULbkOmaigchPEGseoxRGhvSDVhyYVIrHhWCAqGDEjWhSxTveRAVWRPAYXEhDdXpksOpkdHvpDdVMypVwxRWAdxsmPVTghGLlreYhoAhXeQDiOYfmEQOMGgZQjChCqtxJnthglcJTIODTZGBdPMAFPABXOMRyPdhULRpEHceSdlVgIGFcqZZEWNQoJiAuXmFuZOQikyyJbafaDkJNhsFYBgfDrMuTyKOWjWtnffjvYJeswCVGEbIbWHmuskpidNkIDyZcxFjscxyMtuubNDgCmCUMhVVEduwxAeLqPYIBiHGnSTeKprcsEmoaYQwepWfpjpaWLwjdOSGClYobWViSqVNeDxlAnyTCGhNkNPTUnDOZpJXrQZZFukOCoLWHcjpdctGdXlpkZxKseXLlZqhPRjgcjlANDKEGCIvrNvuBfIsalIJvvjXyEmOaiKValbKMQMlZTjJKGXjNfZrsceVLaKutqSdbvoCIZXNuNuQvbhuHSncguQKGsPEFaQxgqLeyHTGqVlLEgeqoiRjJBdqsnIYBkvZAvMbtWUUCewWTdAHoIuZatRZDGeEuFBwIcUZIiWuHwHPqmJbuDusTgkQalPNhiSQAPCeZZjWWTPaelrfwYBOaHustpkNdxAcqWQrmIkIplXIcIeDUNAYJKpMEtTBlohdgsgYdeLOYYCFHCHRciLeLsGmkRwiAHkxiLkBcTpJbMHRhGwpxCVfglHKJAkjDiXEHmIwWCwMnEPMtAwsECVyJTpvfpFEZwUPGEjrNRwnYVGNlyWoUkwIoUQmSAtmwNehASAIgdCcUyUdsPDnyDaZwRxgclJvhSwAOBWnEdhfMZjllUqqoMxUCKBHMdFqeorFhsZUyBFvDiuaARwoupxAgCbNHIXjKKSdELCTqIpkyRGgAnXMYgkJFkLoaVcWxmXtpBtykLJDeOAHadCSZPTuiuPBedQnesFXOndcWKZZDNLGVGMatduHLIRINjnFkvkAQCLFHYWjmFBCNTQJaFaphtuSJrqJFUrPeLGOOasKPUYNnaKkrTQbFJmjMGDZGLQFnMoTgNjgNkCkPmTZRxgxHLKMbjOgynGxWlSmvdBVrIbUJKmaHZPYChAwimCCNTTgNlhHIEdFhphjhtGZCFxqNePnlDGJHOUqSGXICQeEYKBgBUsYlapwRnpsgaPKtPMqlvUKckUjekQOyMFequDiFhXGlqyRCrIPoPjNiSlZUdtbZhjyAmbaOIWXfwLXlklGViOSfrDQZUuKcHRvnmBMjoWfdgZsYokSucrvbiFVXJJILSMFoKGDXkwRPheHNLkEerBnLtLyLKTYWwseZwwtWMNgPeLWCQsPxbRhuqkTOjOUQthACgYqJuUSnOTbgrthZOMybLhJqULNZJJGwIMeRLmZDIaUmMBpLCiAGjQUMvmHGUpaEcxLFYEZbBikahnTLQQaEbyBekAYNFVahLoEFmJQExKTOWVRRsRNXlWXEVrZsyyxoLGQKUwAWHxuUhJLetMjLhKDVMxxFoCdJBWcoZWDMqWUHCBftdxQrgBVsRYHIUcewlwlNNvRlKeuImLfAtjOAkHyqCoUMDNVTtXeSoUyjUxnLEEJvitXqGowCCeRYiiXAkCASZZKiFimpZApxcmntMhHWQhHsjWGBsnUmnVmpkVWOUvFARPWajBgESjmcPQSfCojIxlnxEaDadIQPUhqYaeqYkkminmaytxRtiXvIcgQhilxhfUqTjZoOEMbrtiGFFTuXYABplkoXgtYNEouDnuuZyQKbWCSmMrWTeEtTnbYdiPZXirESEMyoRwgsGThBkugqUPcCrQlPDBJZyDewOwlwc`
  * Evidence: `Connection: close`
  * Other Info: `Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.`
* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: `licenseKey`
  * Attack: `FAtSgyLmtJildppHBqKXmZZNHrLYBxqJfYnUuWMXMHLpbQwmZGrmEtHyTNJKbVugZkwVECokJVgEcoKUugLkDqYPksNJeOfQIVtjENNRgHRLWFGEYYtpbZdbNfYqZqQgWyAMGGUDlMiwFYEnKpMEsQVNjNGsNHKdptpkNEPgYQGvYHYxsNRcoYjZLxQOVLihAkvNqhyeqOnqTmTCodlBldMnjQYhTRUBgNdmpBQWBctpBCUGkLWJqKIlUKLMCYTmlinRLGLVLiQOEowJGxRJaLVXVdwVgOCXVHoCPglfvHUXmilfvulbvCkSlXDdCWUeGOIMTmThrBJnAAGhjJQhOkIEuQTYeMRFpZumswSMTCcApVsmcNtcGNgPBUamjYPfUUTEQYsAQaTuhofZMEHMoZtGgIpEIhkMTOPJxtbSvEbdbqItFxvauFCakFCaQUHvBvduPxAFFBNTLEhlWSbYwVdQwNCKIEFnXUyHUZEErAKbYwqQFRtrxXWfovlXRjdcIjRcvmFjnXwUpMdtPSqArQncpiHbCuehqSqqHCgRUIMhmRdqreNBZuTPaesTotvEPituBjcgPQKZLZiBLtPFswGraDdHWsgjWWExiMkBwvHVKySqYsSOPthBdCeLOuyXZwrBrjTBWKAInhrHnjVHlIpEWAkBGqjBqqipubFriNqdiCOUAsZUhmZmZKoQimFUqBRgQgwpxcqWAfFQBNtoCfLIdCmqrCTtKxKLgLixNAXlJYwShoUpYSivrotOxsdwECEYSBGfaOPxdGKrsAYmZmBlVeUQSldlRokXDmgQhjceEZQRIiaSQLmtCOITnRJjPyCTuFdUrCBRIRCQXDlstfqdgjfPxQWfVkRObaFBtTgomLBEAefbrwGuQrAIHQOTANKwyONcVUqgNwulVnqmoeyWPxJeTkJEbyByTEvRmapnuFkQKSJsEUhAkgWUrYGmqbyUJZNGKdUchqbrorwCVwpcskkogZnkvcKHIBhtGCQABJqcrWrVPOwCfwRNuwpTQDMhkTNZXhBgtYiXYrByRkYMjopvduwGOWgRJTZOQqMVgLttuUiHmvqHgAAcbjXRCdfkNcSMrxJrlRTKXPhpEVqZptVuAjKXmuLsYKYpgHqopGffjIZaRyOKdbFAvYFHiFIxkEWTfkTVdcgFbVyetufVLLgIIiDuqWISbOjokFlpMemNkXrULBsurlthVqhUZLEqSZAYyCuZiqiMPoeUuIaFWyOtFdqZTQqdVpcmFhtMVGfYpfbsXycONIUDdNHAUtBQTNbEiBioXTaDZWDdfeYYhQvmsBeIlAXISICGTUsIcVwjPaXOQgqUeWcpinopprbEaxIaIWwADasmowsWRtVlZXcdxsPBxMmSwfYpbdZjsDfqmWUmMyRlcdhcsXkfTwDmEatZKBqhpreldyVkeVVvswKKFjGOVXvuCKoybJnaOeSBdGlrEbsJLvjNsmVDkYqsZSZGOpKPfOUVUnUCZtxFXShuELNovxHyUetbWIGQjaPRjHEwKCUrpQaENbMRLUyVNnLbJajbPcelOdwhniaaworVPYfVqTWfVBceyiUwhpqlTRZTcHgUSVMqyixqcAchFnlYfJnnGXYKKnAlNlUKowvdmKLBRCMVxvCoTKTvEVfPhwSgpNOBOMRLxQbWMNkmiIyGaeBmyaKVVLnrbmkunrdrYelfywNSZjMTFSUZuRMNHZNWeejsuUqUKAxIEhyXiisKkTykbwosbKYPtZUtQNwhjTECmSRQjJpFuQJDXBxrrEUWsEUnGesioWaJCebHNnthVbTsakowyPLGODNppqWidfQLVKcQkAOcYdEBZHZZKSPhTZWdSleIvARVJdOAjRcMvDbFCfCDXwrTSAUlrNGxJNNqZdQnTgNCOCpXWjuYhSbmbGPQVgpxdFNocMuSjQlIYnmVhxYyiEQbBBDLBjPjJyyaalxaJbWtYPDtfmBhIGLLYiVqdNDnAgtvcmWToORSGXKtnxiYKGIvnTYKlMFMtuWHwwxXRiHjNJdCNRDYqPYUkWAeMuGpffVWwJAdAxEkchYHDqoUAoHysPVlUscHrZsstXKCfWKflRjffZsJqxPM`
  * Evidence: `Connection: close`
  * Other Info: `Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.`
* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: `name`
  * Attack: `rmWVVpPPohpkMolurCEUmMeHcuhRmKwQpFKwVpksphIrHpZWDytMZDJEkjxQjBLYZboBwweyDuccSoKemFwZahbbNvBVJntfACyvNQyCoiraKythsfapskcjEGfRbDvUEUxMdSUSxdkKCVUpVOMTmQkwXjXkQjSiBbVWgwsbYMyIRQtbdApaRrqtXMBbqKrscLxOrZrBffPwPduVHxdvkwInNxkuAlIASBLGbqSKcRoqDmXcTMkAbSCNgiydtQQIbCXcyvSAXaZVUQhqQCToFSMHgUYrYnlrSknjaYvNvTRRgtBGHpikgUyCTtGRFbifUNwQxLGMNydAyBlbPDLdEqiXeLiZndyHcnhPQUAOlQQLkwvkHbaQIQamnrVGwRQrDECClWqeqFZmtpKjIxWgryIMCcxkRyMZaJYLfaSxLUQkxpaxcQDDHrmSXnfhaHXFRqoEaMbudVDKTyTMwoiiwmfgxJrxdDfwcNqJcykTntJIVWRIwxUYZyjJxSrndqlFaMhXEhhZnquqbNNPLgpZQXjCYCfdZPGarOVnxNGkVnnyNsXxtpjXwnMbNYJXPtccNrNAWXDRbCVaShFSPXZGsAHjKfDdyilchSTtOYXgKCDJlrHknBUhIJVFWuciXcvBLbOEURcWSjmUenAOcvmeiMCVTltIbWlJwOyMFWwbMcwJreUZWeEaCltvYMyYFIOZWVDRVZTppGbpEWkKkKhpwjGJiCILxnEgmNFSVOxuqmYagEHCVueaVjxIMHuFMDcqNtAaJcwUwvNneaoWFHrdIODmOiIXYWFLShBQKNbehWqjVaqlgGSCetBvVfuNqhGwhRrrGjlFHREFUWlNZyunbZaTLFgrCFsIuveGHcoljhvGoMTgWLPKPAdpONwHLerDUPjnNAhqMcWeiaAejpVwdhACDYEEwNYBBeFomoBXCQRecHqlmBFmGHEVGeKtwbkfoccsqlAHgdlfUuqtwkgxAvTeqDTXXsRBNAtYDBvFmYEVkUTRVybEmdZgSEZlGdYDZxSGlbYCFwCTyCUEfSdKOtTBukLHMIXbWPCfRCOEQDfyDBcARpkEGFJNVDxJqihppsISrrZbpNewYbNtdGCDZaJnAVBdnRYfbFMjfxDZqtPkXnygcTcpNEQRhKRAhgdxoFnbcSBtYcSvrReYfPsGtRKUOMVNWnkNbUpParvmXZrpPtLlhVgdDeYIgttKueShcvMGJHjIdKkENrHWnHFDBQeQFUxffOWfqhJbiZmNyHOkQsnTietaWSXEdWNfyFGTCEwoEQMFpwanrLKbpgLCjENjLPISisYCipvlQpCJViAAjAgbDyhOgscQPAnwuchCZVOFOJFQqjJJZZwROBaljeCBGUTEokDZJitgkecWDbZITuciENLUIhrfGnKEnqwTKMALstRafiKaYAeOIZJGdVvloNQmxQwpQVBUAmXaRdvdCRhGYbiFDWjMSEOyrGhplGFgXrWowBNrLQeKKaCfiQIOPrAXRlCOVrxcVTYDeiAndPZjNYxbjBEWNdBXxCXOoejtBvDROgKxkevUWWyZwKwceFUPOIQEnvfDNXfYbJcBPcmhwXNeHOXqtvKPyrRNOlcjQBkdMPpDuUdeWrEUmApVtpcuZGYAaxSgUyhTFNiVbbxniZBSYrXYrNUJcquMVmtfIYcEJRIWtKjWZewRFjPrKCIhivcydPPADrMTUCfasMcqsbiCtbXCUsQDdMKxUKglwkPWLiYgiTVoNqxwtpxATXmAIgYvXNyegiTwrGSugwAPJTNGFWQCmWQjjwEhPPhooKOnTpkEnXCrYgKxZFEqXOJFCpHcWirSOgQbwlQHGBLmFskuNaZgKmBWOMVABoPRxNyJDManbasiQhmfMtpRjjjsfegwqvOnCrVshTDOWoUuEVolmfFmVgipDLZDSrLsAjQKJVuaFhKUSNJKbaECOHgwjHSeqhdPFPqRuVdGaAoWNeBfAdxvyXdJfkplnPXFKfDVKLpfTIWUsTJhtxHhiePZWejiSnqYsVXbZhvXFTjOJXsgrJNMqYuCyBmRAAqNIQmlLgeIlEDraNiIyddSXkFTGLnSDWvjxaOaGSYFErGBtxLp`
  * Evidence: `Connection: close`
  * Other Info: `Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.`
* URL: http://localhost:8081/api/v1/assets/tickets
  * Node Name: `http://localhost:8081/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: `courseId`
  * Attack: `oxOLdKxbjVNvEGvAlmatYjmhmBVMpIVeJEoyyQkpxZUTIpEskhSeooHXCsnTGobYSEkFJeEOKWajtBSFtQSPcFdpWTiPgqWpyLQHFyKSYSNCksRTOXqmEmneoejTMWwGcxACOuhFEMrLsorNmofxJWKrFffuvefcgiahasnlyeaFWBiLYJrJKtbiyOQjmOpLAssLSqVJgLFtnchIATPrfYFcsmavDWtxhKBuoZXGjubJiypKAhfvZYvKDgCouKLfknoBWuAxDVJEmSUdGPQCpXwJCfavdVhnnNeOphIyyVpWiKiqbaABSikDlFiTuvekBknSoWExwtfwXXDZeBhBHZnPyWWumOjcjSUObZucrFjXZQvstSfViBZpmnbofbVTeBEWkelOaHXERunbAtmcFigHHjRTkutEhfZMNTufogrxpsWROainoEqwGuULjjlVjsLkOttePuOMqHXRwZdnetZegCAoqmelWXZLYmCTGGciugmvgXRlesWUOcenCGxCyCtVqRdKUEeKZaLmKhHDSQQFHyiQxAkKleYwiEWAkwnNgJxkAVdVlQishGNmPKAEbCWEIWkvyBxpUqcKXasTAtmNApQpktwdcmSejilGkbhJdRoWbBOrIbYXCVrptjmQwDyAddsyjFUninQgonoRMxQjXuYXRJSotbeJXgBONNltxtLVgIbAPrtdUHVMRmNkTrINjCdpnsSLHLRIeDkQtMRmpEcfjXSFjarLMXvHCBKKwwJgcOgtpsfeBemipkyXsVmvCLTWcsXbKFCAtyqAskRCFAWfJgaKpyUPPoRwiOJWUlBxdkineZOUNoVGBiCPqrgKUokPxtCMoLHajtNWjOpMWMjOcBvdVOyHaMifxXkKXfeQMqaKEQlbNBpYkXDHmijPpWClISUKmEFxWXkcCwsYOPSeyFRiknlTHUcoMosgNhNGsrkfgMSuFtqISIgyvFljZsKCCMalqCTSlItIlNDrNbxJUKTdwJFXCSGquqxiDjNlHlNTxbOGcdtYVHbsATLsevvojOqocyGnQrRQqNWfoSvvXAPiCVBlUlEKqxdEYcXslGxsqoayhPAAdInOoTDcGHqqXWbaaubBCpSlcwmuDeSIbaVShrOqvdHgMKieVHYjuNlEsnNJHkUnrsqMYlWCHXYDocCFhyqiaDmMHjvHCtxDQxjcIHyElrHvItHqavsHiiADalevWTjYrdvEmgQZBEWRtDkMCYVghdafvRYEWiwhqiLVsDKVVOikpTWafriiNTDgodTrHnOGSOBZhBtpXuFpfrloMfQMQERCpwYVwgffSnXFNioSGnliipMPkdVJkTujZIcfCSGQKbWrlUBGhnxEtcZJkRaQiibbvIxbRQSKQxJAUHHVnIhcgfOCBMebTiMWWoPgahtFhjEfJWvnUOIhBFWYHrUOsUpwWKrofTTNDDnnxTbXRBwocYhBAppTNBxCDvByQCMTixUJoNcvTywqgkemajIkYllkXWRqtWsTEMNIUjbBPiYXNoJBCOqTGwgcXrEIPoggOhqDkdqmadvSxFJKOysMtvcmeIIhNwpFbCOlgansremkMmeYKnrqLRNCxvVsfkuHHjryUFZNaQpNtIdXqaVhwWKalZqhPBZdTyVbDSDhUyasCMTRumHCbfSiiioEovsDicmiQmnIsNtTeLhFLVCIImmRulaPTRiHuAiuLpdFLTwNoRIxfQlmskRxFllSCOwQbdapZOcoNdbQDsdVEpblJQctcAXeylZRdkCapjAZEjBioOBBhgGLvSWyjYbdjfiGaoibjQPEXyxZskGnVxAkVdneAHjhxhBmAYbRcUwmeMKlOWqSoNBAmUdMsUejuVeNZkYhNDsyvRfxUewTClKmxNcfIVSjjRVZaQCrNAapNlCwrIboKTRJmqWFjQAGqtLEohQkackaMQVhSTrRuYxBsSkEmjTSXHrnUqdOJyPPRIasuUTiPHSZjwlLMFJcZQKyeCBuRQIvuNgFSqBlWgctBaOvxHxWVgNbPBJIPuTOBcHySuSNcIYDHqgKhePyWieiCGILpFbqJaxshlWgUGXYCusVcKjoCYUZPYuohnwGNGhpQNaFVVAEqoko`
  * Evidence: `Connection: close`
  * Other Info: `Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.`
* URL: http://localhost:8081/api/v1/assets/tickets
  * Node Name: `http://localhost:8081/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: `justification`
  * Attack: `HEeWNhFbBebBQEflteBZbOTcPtDtVKWGwjbcenXQRtucQaeQffMpCWjlDPVUmlmMZfNXvOTxckiTxxJsHTSeblqgIIibWxOkehEFyiOteHAwxUJAWMCibTYDvwDdEQjqYTyqeJPyudNlfyZUmrlKOsANpQrTXGxXCXHOYAuQrwSGpjbZhEFbpKssMYtXKiiottKdklPuyQTHRkeZyDMWRIpNSoXeRxPCFFVvBgRDhfocZOdKydDiauqUlwJPZEanJXqBNJufXZmiCoMPJqhhlKXKhnmZJtZlVDZdvUfAltdvSJdsMJtxjnuuJsyUiqZFeeGhuZHXJGNqdQtEkTlbjZiNpoqxoQCDNRjvnPfxqPXIjwNpJYuITsdfskuxfREVXBpAMqyJQUniFWJXTwtBMPdtwLsaFTMNfFyQsqqllWfkQorRbqcsXlAUdNelngSlmFCwIVeXKQhScfWIPYJmWHbKiwdBXeBBCYEXYdncohCufNeZHeaRROlewadryTSaQyNNvcWwSutupYDsqYsfwKmWuXbgVidppIenPQyYgQIrYAHahcITsmnoSnUtxPeZmxbkOsqXNrITySdIwcJXMhXNLrkVuIvRdNWltoEqnOPShJMFBGBxObWdIIogClqOWpdciVmEgxXhpxsPbdrpyMRTeXoMpRvcrenEDifelOlsePEnDsRPxkwJnLWxDSikIudtWagPYxVkgnKvmhSMjwMincvnKbxqjAntREfLrtQiXDAYMREnBElHudiGUlAWJjrGMjvchEtJMfZaduCufsyNQgnpHEDdatbCrjNigCJDDRNjqSKkGEXYfOpwkRiCKpQcwAZwIohGxvJcKerOjJNPTydudqJMvmutQAysXivpaDMmGddcekJiGIoLSUvchdqFksDNbHRCymsjXaVTpLEMtIEACJZiPueSqOXhGGFxlIjIanHYZeHQQcfVRdRuRbfFEtyCLLNSLDSTXfrUFxVQJskvvYuRcnvXkqonHItADGRdNxMJRFJeCUtytAWyyZGEMAOmXcKeCeutoWkniScNxIhfIAWtDeXrQJWramkbIqBrkNbSEBqYdhELAtgQvnJLOahtlOyTjmBDhxhJfLBSVteXMbxlCDpdYREmgfLjdmNxlVilWbQguKCdwamAjDWndRAWsdrSmRmkOxnAYBhnBZtKgQxVnbyiFaywhGlUuEAYgGJtISxquIvRDdaJDqsfPBIlnEZqASHgHtNXSIZymGRLRaMUlqppMtLNHwxWErhaIrkGBmQedyjJDAhgNWsRKUEuXgDIsxFoUpmOoUAZagayImGLnwOATRXhagMnuejnQDIVmBuiuWSiTTIsPKKNmhHoLjpIPSjJeesQlMUwylrnbrMMsIotXLEpvypuudKSAADIhhIPtmmsVWmFFEXHBTBZxLhCumxtOccafuFOApVrMqybFfaNrCtRgVtRqtVxLfFxCkoibPGlxXNTBdIlsbCtfcxhWQTgnJfIpbQdIUZnlEOpaLBGXSmUwsOwdvjHyRXBcGibQRgkOxCTyZWjhIQNfDYdsdhrgYYaygGuUWYYvVFPgWXjUDoQkPQnCgOJeZvScDOyjeoIrAdunLIkToRHyLgpsLqNWwLwpBxQFFxhLPmeghAyPOHSqQFtUDYdBltLirrBfvkhcyhLuBPuZCFHbwbqJdZDyjkwrfIbAkUQWvwrHXCburlfWrWKuXYloiAMcIIqANqriGIPGTlQeAJOFFZjKhaUvMhEujhcUXskDfHjShILUXghgIfLsjWxAOWgrwiOsupZvlsjQWwGqQatmSrAHLDJFJXPRhabetFCsviAEPoHPCFgTeLMVkcixAxymajLmLqcgHwBfUbDKbIrYjnQwSNvqhbbluHAAVtwEAIkjZSxilIFSJOcwVkhKkHbIYCQvxyAPokiehoyQbksgNdbGULFMeImqHiTHvkVqkFaQwAVeEUHMcLAgqIpYUntilwVEDrJewqTvlnvkZkvidGjiFTdLPkocpDihxtwQoiTQjmCryyYHiJOrkKfJorsWJvsFEVZPHXqypTHStSStDUrSnSsSfqFcuvscsuYykwSYuDQyjknGfqWqHrNUCYT`
  * Evidence: `Connection: close`
  * Other Info: `Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.`
* URL: http://localhost:8081/api/v1/assets/tickets
  * Node Name: `http://localhost:8081/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: `labId`
  * Attack: `lZMlJENJWyAKdngAVFNdLZgfkltqoxeRgJlynSJRfcmHooAdRRHTtXieORraVKpWGcWZDBoNPfjUxuNmIFlkUoQcSMGoXFCiQxYYajlHsZDHcNZObteuNIRhnaKpmsCFIwnqiEfeDIoBJROWcaMBJrNAQTktcDvQUFZPWTRQbfouQVLZLcymrNJqxKbMGcZxjbxxVvSwoooTCGMfKEilqvgOcmZrgdMfrPfkosgZuygITbvIsNyHBkjXhGmCyrOYTHLQMHuEPcxifBOMlIyisphThcCXEeRhLkFDoRXJDpjoEkXcMwqbQhAXBwVQHqRlvBJIvDEuTAiTMHcCpRnDmuvbThSiMfTMCxIxcJdCukyUBgFkrGavlnUyWaKADmFoCqqokWgHvEYFuGOwbZeJVCWHLTWTSjgRHmkifCKXbRkSAJNviSbOTjBIUPgGchuQxqTtklqjDcAbJgVGxEkKpHWIlJyOUPbAMdEkklxiogcmDfGAxiGprfMZnZvsvVjINPMcEdHimQwaBREyyHuHFxtEoIeLDouTroWusxKXFfPENvCkaRQTPeLSwWjUChDAjtxcDIeQagrHkhqRIgTJXgAeZlrIhwvEouMipCTGAvLRbVCgWFRJKbQCBfqIUUcsMPcvIXIVfaaZTunYMjmioiqQyyGseBvHLTjNJrEZjVKtMObfIDJqnNgSbrTtulHMvrQQNakcqZwUJwErxEncPNkJrEjOUYVDFKfPhTaxdJMItrNHhYjcppssKHPJsEdvyqnvpUPnujUpYNEaKKlufvubrapgvyWPnNmuwyuQXvrDjMJqYTvGGWoaXiNtZIAgwOllpqbQAfTBKiGGHuuBhdCGssTwsNPUWRZbjjyvVnYKERjpSNYCaEUsEfKxMthWMxpEPhvjrcLLtsqiNtgdLRaZUDqgGSDVRhlytLuTcLFnPgfJIEDENWRgIlCIgHcZpIuTKvmnXVvaoeOEZGIqlhADEIbEiYVkaVFgNCkQFGaoWWexdgmmqcJxuyZTSlqQFhcvqaPtBwFTHEjuXZEjRMiXCSNTtZrvsMJdQkTprGdceRNlUyEXyKAlOtvJfYGcqYSQRmYxjVrXMBncvRKYMiKEAmvscHdqDEdPdyJtkXxOwEKbvgYPEaOKHvYKlLIWEhYvrmhDYFBToOVQwpkcgfsPBMyYiUbYRmAcfxdaWchpxgrUnNqLvOJTPRgDcAxNaOjiDvgsXYUhOjXWTdyUNUkfsbSeKXTjBNhDYjHCuwJiUjYoqdvFdehStgaeAlSSdQlHGcUVbhqbneeLCvActTracLJNqDuxLhsutgGJEskXGtNRivSKAJaOErVZMWjilwcbADstsXCEntDFowhoFFJNnIDcmaiIvaGXbnHMXjCWXZYjsBouJTgcSlQnSnIKXoEcgHZMtNbYrsMFyXHycOJntHUygKYMtOuKlKMCqlAZDBbhRErQXFAUcJiKuvVGfVMvXYZbNNydPWeOynktJZXojUwkSAenlsKjlidjNHRMIHlGCDoYawqtcFuLPbQQWtKyaGFVajTxnyaVBYctTHBUbmLCMHFkwRjdPpevUYDNOpDhtKpMqTwBIxMHqRvDwbCoMQHWqjnZNNwKOQmSNxeqmldtnxtxVknNwgIxjNuCakNMkpgsyYsQljwIQrAuGEBYXeKiSSABjqqTSoXllRlXVCWDKfqrENAkFIZeHxiohRynQOElDXxJNRvVNdflsAsLLLieRnRdpeJeGFfAMXmlYSNKXJiNkTvYXiwHPVeoMjgLWWbgouFiyCDsvZpOlJxtAKjUPoXGZKxxdxiKFPXxEWMjQgsfyeeJwZprRubdBbwQNtSGDjiVsrxriXYpqlKWChdqoqjYOrKemiofjjAtrqSxQDQLmRABZDqoNKyjXvAZnnKQhKcsASmZugKEtovdmGJteDKDCdVNglobDJNXuQGFlLGDddJFdXFPEGjyUmbtyVCRXBaEiBviRdQDcUMewvvqLXTSmZpCysaLLfQDZgcJQHvCHDrimdKlDWqWTVIrwNPTaPSPusteRGhWebMkBGiEQagBYTEIZZRepUjuVIFMcTYHKGPRuaWAcaFwipQeQThU`
  * Evidence: `Connection: close`
  * Other Info: `Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.`
* URL: http://localhost:8081/api/v1/assets/tickets
  * Node Name: `http://localhost:8081/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: `projectName`
  * Attack: `vSdAAwFINvjnbbavEqgbvDUUxxmCYZNQJWVpvdqSxxvDGYmdvSBncoFvAtVEykxgtDreEUAUBksoOhSQvqVVMJGltEexaWlfaLYMBDfYVYHMdLeWdvTSfORrvdOEiQPtKyHINbWIPjlNwkuFCjNoZJHUGnSqnQsXnJSTJQmNZLNgLuHQkHqBRIutRRlnwEtGfSkPLAQFOHXbSUPNhQEiMnFurwGwaESmsRPZAcgfLgvTvRCdjvhDZpeBXsTdbVfpENkNGKQMFjKTylGKBcVTGJpFCZHKYKVVgWXfcdPclhaZPWrxNbdGigXFuVWVDvJnOxMcPuIJERkAdiHqDYxyncApnDTZWtCDtWRowvLlmxQPbOVjBHdNumMmHWPIBDZXlRYKkmADCKfuWrikQfssWjbeSMMvNeaZQFvDyLPpPKkGwGGbAMrtThANXqSOBtKmytrORWYQYOArOTDyaRKrFUsXPdqZreJTUJnCAxUHepfvJDpTHggIPUZlTDmjwydKtawPHmujLucaknmamwPBTOOsdUpKKvXvvTUiyLecxeWKJJRpEEsBUEHyexEmfoWHweDqMNEjpeZmcEwPPmfZQwnTQvMTorUWCJerDhhxYJortAbmhtYgZcRnLEjPilJetOZCowyingfDLMctWMKjjySkMgpEKgxBSgjlwhWYlkWPZipQOcOEengGCOCqmamqJGclDgfwDmkMixEpulNtBoKQCZGktmusfolNtPPMyWRhxlhiDPagFEHlttsTLGufBigqAVuVNIOvKAEsFxZbfngAWSnVjDQfuNAujmDVakZtrOjVsCHWhffavQDeXhekoQJPMPlfeKGyPhIRLXapNyLOTpgLQprEjrCLyAgHlHwUVjefCdAUGgAyQDjUVUsChaYVfvjGlslcNhmQOwYcPLPJlWKHFoLhqxHWVDQShDcOrPkpYquyGxtqSXXxLgCmHvnoHjxUtDyZqAcuKHRAvrlGqRbrefTnfcsWqKUOeRWNDqGfhBSJGqvZpLiIgtBrpSBwFnBXApbZKxWrForLcfVwYyGlKslfbdSKmTVgtjliqtxCqkmEJrwYqBTQisbtZxEIGKgRRbeVWeLBGOXapWtlUVHeLmGJeDEKJnPPlNaxfpepvrKKgGgsWvHMtlDSEBOrKpHmRFtArpvsQFjaABQylNLfXmhypGDJXlgCKbtTodyyODyQRoIdvDQlysJPRSyrRxfxLrxxjVmwZAZndsMNXKFjilEHnDpWeMOipbZuhmwdrxUiuKThQXYcDNAwFyvMsrXciVmkNhVYKoTqlHTxNAuxxFulpMpQNkSnrXSytNuaJpACnjNXuWXOXZiNWNKZJoQgtXPCwWimquEcmNmCQgissSJaqhPnxgwtrIZXabChZUeGshtODGyfLjPphgXYbRZEimAvonDHkmQLGfJJRLfYEkCbDuFnlAZEuUVVXifmVNWfscFAxffkPJIcBJLsoFWDReeIwjcrLUsVVQPMQcOfvTRKGnekXWjNZkXTxfwqOpFVNOAvroIaJHLpYKMuJTiwinjRdEmcQchLZXOKRgKBltWhaEOmrWsvdhBexWFfHoiWeenGimZbuVPdcCgBaNaSdDcrUwhCpAuvYLOcfjWDQRDjFBiTrWlELIHkDqtgHCVQxoiyRpvUGtUWbSaeNahvcZsfFQJItTscfxcdFlNfhIwFGVMRxWacBucEKdPKrgkUCNvYMwlrbYyvFwBXJlWaxekQweWGyVcvbrdlglQIlePfqhDlwZGtOndXaGqwEhSucBMorBBAbQQvetnnjQVJZpscWrORUVchaVdTeeWgAkHMGgWjNgKyyhJGnNikyHOnXetHJEhjvJUAnEYBpDxrheNMcACibiVnrCcoHeBSkgfmlfPepeJbFvxikstDOfnjGfyljKtYQwspuJkHQaHVPlfslslJTtGZedaMLthRgiikjdBmAJKRNGPxRKqVAdEwIacdeqrlCWcHxFFCrMfZAKuLtSTIrdfJUVYmSVDSiIGdowfOmmDnmkEcsyCGewqJoVjZYRYOrYmNvpZgBUpinKwuioaQxEfUNfvnUHYdSbEcTPMBPkIvoMVCxxTRBpNB`
  * Evidence: `Connection: close`
  * Other Info: `Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.`
* URL: http://localhost:8081/api/v1/assets/tickets
  * Node Name: `http://localhost:8081/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: `requesterName`
  * Attack: `dWPqvJNNIYyDfesQnocNDvAVEccMoidCYjXcgGwoCBKTIlNhrxjadxGtbnROiTiAvtTqPfZFbejLnymugQSaQsQODNjhNurjHixPrOGnAIOoHKOTJNsgIMKKSnrNeVmaTeguKkguqxSSGrXYMraUlVgTalHrRIiPmMKkacmDwNfYtIvuDEQwIhkwPfuBlYdBPvylaSJbsEZjULjSFefWdThyuRKqoFKjNoLrQKiYdSGAOVSwKhdNQIDCknxdXXMYrWtATwgaaPsFlCflgGgUTCtryTGXTbgmChwkoIrkglJXeKptDQdbSxPjbmkVFVuLtmZyiqvreAFPjiJTodmIWfeTKoGwrJvOGqLIpgvFkNRbCIhTXPyLlxDyIAmYfjypJtoGAZOIfLNSVFJfllSidrvRQffKJpyXXuYUnxOcMiLGnMKfkmvcoWnRJdKvWMQUxgeMYIGouYVLNxofrHtDOiWKacscmFJneUCWsekONSXhwEZpsdvRfGsCejkJaMWHRgoKulxtyyNejrShBDxjoXFbgLpyFGyrGGtFIFjWlemInvMJVolXqBLNbvGRNWLvtdxYEltGaiCVwLfIwuUckmclkoouDsAmeVNNupgrYFOUPFmGtCykCVaGpelroOgdUdKjYoLvVQGpogUQRkZcoHdnQSMixSbMFLkqIcCknmVaCmdCxlyjDpRVSYjdpDKBZmCxgMYoXuvemWfSnnakKiCXIgBdQmKqmAvYdgroJrEcOScmPGAkkVlfUIDphSOdLUHMuQMvatwtOpGAZGIaeQRHAMCFamfxiuKfhJnOZtnSQtcyBxKQlYoqEBIELOiUoFixPudrLGrVxsDEWxReqHcjDtvkNtufpnByryyYnfmquaWKbVbrsnILRNGAyeoyALigahOEQIVuiUOmJhUREmfkslspvrHnvchvnkIpVytQRaliqHtpjdEKhlUUCqPdHqRQdurDHHFYAXiVnHMAgfSlsEvYUEjqOPKrWFOfEyraWdaapbKWKjUWOVSCVOJnuldlcMGydijymqHciIuMssfrBKpQFyPCLZDwFcQWNRKEEGBLZMGJxpoFYtIbIbWsdQLmqLUqvBaOfJjBebhOXHmjwKUKqRnHWgMhIQcGkIxyHcSwHItHyvXcaygVHgrjlprBNQhmNlPhQEeHSjxmPHTBxSSHZWMfyCJbBwmJMWpghnGKHvLaGSvYZvOYOsBCQQPCHdIlQBowmxBvQHnKwicqgmiLCfMFVysPxPumxqkTFQCRJTlnPeBkBBuiIUCcnyOQDhrFVdaxAfUatpBwxHUkffZfJINibcaqBOQFxdZphcrcMmXFmnxiRQLWxUvWIXhYIpAmhubXfbaoptnRViPcinBxsEkTIVwCttdWZAKpBVtJQDEeVyMgoFhPwUkvjlTbtKitaBmKHXWhnEiJOhaXsodOgFsltFUdyhuvROExIFtWYgmheclloitjPdqiuYlHVsBSYlNnqIbhLgoFmEZMlfICkDXJdoAtlTAbfsMpXVStyuIXYEckpKYUlTVXirBnCVDRywiFuoYVPCpUZXbnXltwsSMdXqRlkNZnoLIyisCFttRdolonsQLMkGRslsaZhRRZgDTYIlBcoPsKkapsVGfPhfgiBZAmxrlygLDOxVfERPdgKqgmqNJQAkwyjlNCkSPCEUFNvgfbJcKWdCHZYWlikbfjGGdNHnYsAyLxhPNeHZAgdPTseBxIIrOpMNpIkQrRAVZEwojxncIrdnTdAyqvnyvhmNfDwHCRQUNXIlqwNdTedAroYAItuhdqqFEDrxTxljJxjKfTJbyENtCoXGBujAniMIRdDgjPcsoYhipoBIYCfNleDthKhitCpQiwGNAFcUZDETXsOdonmvfMRbCfsIfqGwKuuJuoriatpaGaTJOjbpwWpOHjxLXkxJQHtIKrTxRAjHfwRZUUoUkxoHRCXkgVCZUsPYMhDQuUvlNFkrLeWsrIqRbFiTClIFKKOuxuHRvnAndOnmVVvjehADRsmQnTOFaYCkGJkEBObArHmJSWFOsAslRnUhwhykGPAILOaWrQjTltctAmjfSUiJNCLptERMkdVLoRVpsfHANYarFj`
  * Evidence: `Connection: close`
  * Other Info: `Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.`
* URL: http://localhost:8081/api/v1/assets/tickets
  * Node Name: `http://localhost:8081/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: `requesterRole`
  * Attack: `YAohdsIIPsHXafhTkhJfBENmcuLAbFykTPEyEJxNEvtOJsWPlFJulQHKCbKaJBEHOpsaDntmlsdqatZqPDOANeQMWEBJZjDuwgAGvDygZsJtYyBJrnvqrOGBVAocrSIaxXMlrMjBjfXpfOVQqsTeLtjukdIODbWZtVGqNyRxfxwWNlBGwkuIwpNVhowdQNjtVTmNlelViNhvdUUSZjFbHKNTfqYoHNWDJIoCASlAEesbwuRsHiMhmlipUdZCoIYFiyShAApZfXBAimrkalLhwhHcLBxDdmdRafgcqiiZMArSHwykfaDrsijtSqacUZDiVwuSgKUAfduSMJuTUUVmvidgoplqkehUunUaBoekKchZErvERuJVPUuxRmRwXptkcrZiYeljvxcPrAKNYRQUnJpLfbDjQSBjsPgjUPrwsCtmQxQOtvsLyFFqwfEyrWNKsRfPbwtMQNWiTnmmXUTdmyrIJZZALHognFywysZhyPxnlkYEigxNcXAZMOYlCuFKnByMAncdecgBjMAtuyblIApmAMWiRuXGPXhPWhxZKFANifIkYHRGXTkUTrcKcTvCONAgMAlXTCaICLFkoEyWITLhKgjhLUQFTumGnkIhYfIOVpRsnrFXNubOJmlPZXPXYjtYKBBvQyqZJoTPsQhhcqQZBrUodHGrevFFAbMHriqYCEyeJlgudxSxCmrBxritmYxyLfVFsRauLuxObrnNpIkmgnJMkPZLYmlsNliqAmpjsKnkiotvBrcqLFwenCjBawLngjUQLaePKgDTpmXQQmoxkFyALFYoLnvVDkdlwfBmONhHojDGVLCPPTYeFQGyJbEtAtPUKCxmEyeNnXmgdAPdqCkgAfdpFtNNBWwhfbpXlYTpBRGaHOJEVGSuARHMWqUOXxSntycWDtqeaUuMOUgDDfumLbVLmfremLejEDrkuBdbsliSaRpELayYwLXMbBTqFrFIJXXxFxBJSxaPqvdDHZInAXlDYJQOBZcoXdHfjaIKuWqeWWLLBUJEXBePunxXpCqrRAGEwdpuVGKlJrLeloibvRvmRMTiUdsTGOtvUrBwoTxNoBemFBSmKRUNHmoTRdcdNtATQvHTGEvkXcWAZjRPUoWvJUCpBVUvalSKsCNdUYpmxSohxOxMSJSxSiBStFWhHHYJRCVDFeNOljDHNNaReGZnAVhMvdmgburfOMucbgOJqkOAxLiElcRiQNbwNGTQEtZbmqQGmOtigcIuNUsPkImTtdWdZvmfUUtmDICfguuhXvjHFApXaluIRYROvJbwuuqjVKqfHyPSbwbMacIPvwvlQSeDTUdBFfZDWySFBQFdgohFxwanXASNrwDghmqcobsYAlHEyddUvxiXaDQqqjuEOPPhqdwWojDWRZducaIFDcqkTyIAUvFOZidMqVQAfcCQgXprLptiAZshBFRUFtfIoZmWUNfYybrrZoAxFiTbPgPPlWEZNqpVhKiudMfOJDLMEJPiBdaQuMDhWjnrhUFTfVNRTvoQxxxXiGJxrkRSgchBShlhsyKTZIVGhKPmVMseMYsoqOJBgBAVKHYjdLGdjMJjZNHtbNmmyZfgxIOUUfpLUnpXRYYWxYhXZNAQiGjgfMTjAnQVRnsVmLBndOPVnoiRsIdDyEwCljtLYcxQuutspEtrwAhODwsEZacqIdjRyRprkkhSHhxyTAISTYdQbcZoTOKnCJEhuvjcnRpbDtdWwmoGXLssOLBQoFTskyRHFJhrHmgEFBQUGMKAyYngScLyxqLugGiBsRfwQhISRLshmXbTnqPkugCEPMMTpigjqRekCMTmrLMAKxDmffPttsbKpVOOhiZBuwWvjHmCleuWqmXTUgtKhXJGaCvZaYHWpJfcEOUcbdJkAeQEeDFGHoyhdQIIyMuvtNEQLbCjbdXHaxUunkBDpVNDHLreLWEqTLImEjVhsOOYqWVHjDPwSqyMBldNOCbhTYVPkqvCZQhUEAEpmFVMTCPCPJKRgQYpUPZUREoSnoslGJWjSdIGbPCmtcQoYQoACZhSuYMtAkTplKHUEGgNuDtAYpFfPYlIUuVIytJybGnktNRHSgmpGYVNLxfGVdAnjcNPVqWB`
  * Evidence: `Connection: close`
  * Other Info: `Potential Buffer Overflow. The script closed the connection and threw a 500 Internal Server Error.`


Instances: 11

### Solution

Rewrite the background program using proper return length checking. This will require a recompile of the background executable.

### Reference


* [ https://community.owasp.org/attacks/Buffer_overflow_attack ](https://community.owasp.org/attacks/Buffer_overflow_attack)


#### CWE Id: [ 120 ](https://cwe.mitre.org/data/definitions/120.html)


#### WASC Id: 7

#### Source ID: 1

### [ Format String Error ](https://www.zaproxy.org/docs/alerts/30002/)



##### Medium (Medium)

### Description

A Format String error occurs when the submitted data of an input string is evaluated as a command by the application.

* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: `courseId`
  * Attack: `ZAP%x%x%x%x%x%x%x%x%x%x
`
  * Evidence: ``
  * Other Info: `Potential Format String Error. The script closed the connection on a /%s and /%x.`
* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: `departmentProgram`
  * Attack: `ZAP %1!s%2!s%3!s%4!s%5!s%6!s%7!s%8!s%9!s%10!s%11!s%12!s%13!s%14!s%15!s%16!s%17!s%18!s%19!s%20!s%21!n%22!n%23!n%24!n%25!n%26!n%27!n%28!n%29!n%30!n%31!n%32!n%33!n%34!n%35!n%36!n%37!n%38!n%39!n%40!n
`
  * Evidence: ``
  * Other Info: `Potential Format String Error. The script closed the connection on a Microsoft format string error.`
* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: `labId`
  * Attack: `ZAP%x%x%x%x%x%x%x%x%x%x
`
  * Evidence: ``
  * Other Info: `Potential Format String Error. The script closed the connection on a /%s and /%x.`
* URL: http://localhost:8081/api/v1/assets/tickets
  * Node Name: `http://localhost:8081/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: `courseId`
  * Attack: `ZAP%x%x%x%x%x%x%x%x%x%x
`
  * Evidence: ``
  * Other Info: `Potential Format String Error. The script closed the connection on a /%s and /%x.`
* URL: http://localhost:8081/api/v1/assets/tickets
  * Node Name: `http://localhost:8081/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: `labId`
  * Attack: `ZAP%x%x%x%x%x%x%x%x%x%x
`
  * Evidence: ``
  * Other Info: `Potential Format String Error. The script closed the connection on a /%s and /%x.`
* URL: http://localhost:8081/api/v1/assets/tickets
  * Node Name: `http://localhost:8081/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: `requesterRole`
  * Attack: `ZAP%x%x%x%x%x%x%x%x%x%x
`
  * Evidence: ``
  * Other Info: `Potential Format String Error. The script closed the connection on a /%s and /%x.`


Instances: 6

### Solution

Rewrite the background program using proper deletion of bad character strings. This will require a recompile of the background executable.

### Reference


* [ https://community.owasp.org/attacks/Format_string_attack ](https://community.owasp.org/attacks/Format_string_attack)


#### CWE Id: [ 134 ](https://cwe.mitre.org/data/definitions/134.html)


#### WASC Id: 6

#### Source ID: 1

### [ A Server Error response code was returned by the server ](https://www.zaproxy.org/docs/alerts/100000/)



##### Low (High)

### Description

A response code of 500 was returned by the server.
This may indicate that the application is failing to handle unexpected input correctly.
Raised by the 'Alert on HTTP Response Code Error' script

* URL: http://localhost:8081/api/v1/assets%3Fstatus=AVAILABLE&category=LAPTOP&departmentProgram=%2500&courseId=CS763-F26&labId=LAB-SEC&q=laptop&page=0&size=20
  * Node Name: `http://localhost:8081/api/v1/assets (category,courseId,departmentProgram,labId,page,q,size,status)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `500`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets%3Fstatus=PENDING&courseId=%2500&labId=LAB-SEC&projectName=DAST+run&assetId=637647b7-76d9-449b-a339-42bff4784d55&page=0&size=20
  * Node Name: `http://localhost:8081/api/v1/assets/tickets (assetId,courseId,labId,page,projectName,size,status)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `500`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `500`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets
  * Node Name: `http://localhost:8081/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `500`
  * Other Info: ``


Instances: 4

### Solution



### Reference



#### CWE Id: [ 388 ](https://cwe.mitre.org/data/definitions/388.html)


#### WASC Id: 20

#### Source ID: 4

### [ Cross-Origin-Resource-Policy Header Missing or Invalid ](https://www.zaproxy.org/docs/alerts/90004/)



##### Low (Medium)

### Description

Cross-Origin-Resource-Policy header is an opt-in header designed to counter side-channels attacks like Spectre. Resource should be specifically set as shareable amongst different origins.

* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55`
  * Method: `DELETE`
  * Parameter: `Cross-Origin-Resource-Policy`
  * Attack: ``
  * Evidence: ``
  * Other Info: ``
* URL: http://localhost:8081/actuator/health
  * Node Name: `http://localhost:8081/actuator/health`
  * Method: `GET`
  * Parameter: `Cross-Origin-Resource-Policy`
  * Attack: ``
  * Evidence: ``
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets%3Fstatus=AVAILABLE&category=LAPTOP&departmentProgram=MET-CS&courseId=CS763-F26&labId=LAB-SEC&q=laptop&page=0&size=20
  * Node Name: `http://localhost:8081/api/v1/assets (category,courseId,departmentProgram,labId,page,q,size,status)`
  * Method: `GET`
  * Parameter: `Cross-Origin-Resource-Policy`
  * Attack: ``
  * Evidence: ``
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/allocations%3FcourseId=CS763-F26&labId=LAB-SEC
  * Node Name: `http://localhost:8081/api/v1/assets/allocations (courseId,labId)`
  * Method: `GET`
  * Parameter: `Cross-Origin-Resource-Policy`
  * Attack: ``
  * Evidence: ``
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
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

### [ X-Content-Type-Options Header Missing ](https://www.zaproxy.org/docs/alerts/10021/)



##### Low (Medium)

### Description

The Anti-MIME-Sniffing header X-Content-Type-Options was not set to 'nosniff'. This allows older versions of Internet Explorer and Chrome to perform MIME-sniffing on the response body, potentially causing the response body to be interpreted and displayed as a content type other than the declared content type. Current (early 2014) and legacy versions of Firefox will use the declared content type (if one is set), rather than performing MIME-sniffing.

* URL: http://localhost:8081/actuator/health
  * Node Name: `http://localhost:8081/actuator/health`
  * Method: `GET`
  * Parameter: `x-content-type-options`
  * Attack: ``
  * Evidence: ``
  * Other Info: `This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type.
At "High" threshold this scan rule will not alert on client or server error responses.`
* URL: http://localhost:8081/api/v1/assets%3Fstatus=AVAILABLE&category=LAPTOP&departmentProgram=MET-CS&courseId=CS763-F26&labId=LAB-SEC&q=laptop&page=0&size=20
  * Node Name: `http://localhost:8081/api/v1/assets (category,courseId,departmentProgram,labId,page,q,size,status)`
  * Method: `GET`
  * Parameter: `x-content-type-options`
  * Attack: ``
  * Evidence: ``
  * Other Info: `This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type.
At "High" threshold this scan rule will not alert on client or server error responses.`
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55`
  * Method: `GET`
  * Parameter: `x-content-type-options`
  * Attack: ``
  * Evidence: ``
  * Other Info: `This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type.
At "High" threshold this scan rule will not alert on client or server error responses.`
* URL: http://localhost:8081/api/v1/assets/allocations%3FcourseId=CS763-F26&labId=LAB-SEC
  * Node Name: `http://localhost:8081/api/v1/assets/allocations (courseId,labId)`
  * Method: `GET`
  * Parameter: `x-content-type-options`
  * Attack: ``
  * Evidence: ``
  * Other Info: `This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type.
At "High" threshold this scan rule will not alert on client or server error responses.`
* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: `x-content-type-options`
  * Attack: ``
  * Evidence: ``
  * Other Info: `This issue still applies to error type pages (401, 403, 500, etc.) as those pages are often still affected by injection issues, in which case there is still concern for browsers sniffing pages away from their actual content type.
At "High" threshold this scan rule will not alert on client or server error responses.`

Instances: Systemic


### Solution

Ensure that the application/web server sets the Content-Type header appropriately, and that it sets the X-Content-Type-Options header to 'nosniff' for all web pages.
If possible, ensure that the end user uses a standards-compliant and modern web browser that does not perform MIME-sniffing at all, or that can be directed by the web application/web server to not perform MIME-sniffing.

### Reference


* [ https://learn.microsoft.com/en-us/previous-versions/windows/internet-explorer/ie-developer/compatibility/gg622941(v=vs.85) ](https://learn.microsoft.com/en-us/previous-versions/windows/internet-explorer/ie-developer/compatibility/gg622941(v=vs.85))
* [ https://community.owasp.org/Security_Headers ](https://community.owasp.org/Security_Headers)


#### CWE Id: [ 693 ](https://cwe.mitre.org/data/definitions/693.html)


#### WASC Id: 15

#### Source ID: 3

### [ A Client Error response code was returned by the server ](https://www.zaproxy.org/docs/alerts/100000/)



##### Informational (High)

### Description

A response code of 404 was returned by the server.
This may indicate that the application is failing to handle unexpected input correctly.
Raised by the 'Alert on HTTP Response Code Error' script

* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/`
  * Method: `DELETE`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82/
  * Node Name: `http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82/`
  * Method: `DELETE`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081
  * Node Name: `http://localhost:8081`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/
  * Node Name: `http://localhost:8081/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/7318585339689678614
  * Node Name: `http://localhost:8081/7318585339689678614`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/actuator/
  * Node Name: `http://localhost:8081/actuator/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/actuator/2686981163458160937
  * Node Name: `http://localhost:8081/actuator/2686981163458160937`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api
  * Node Name: `http://localhost:8081/api`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/
  * Node Name: `http://localhost:8081/api/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/5647472124897958415
  * Node Name: `http://localhost:8081/api/5647472124897958415`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1
  * Node Name: `http://localhost:8081/api/v1`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/
  * Node Name: `http://localhost:8081/api/v1/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/1349410141405537973
  * Node Name: `http://localhost:8081/api/v1/1349410141405537973`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets%3Fstatus=http%253A%252F%252Fwww.google.com%252F&category=LAPTOP&departmentProgram=MET-CS&courseId=CS763-F26&labId=LAB-SEC&q=laptop&page=0&size=20
  * Node Name: `http://localhost:8081/api/v1/assets (category,courseId,departmentProgram,labId,page,q,size,status)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/
  * Node Name: `http://localhost:8081/api/v1/assets/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/2505082135690257812
  * Node Name: `http://localhost:8081/api/v1/assets/2505082135690257812`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/2116209052000498119
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/2116209052000498119`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/actuator/health
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/actuator/health`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/allocations/
  * Node Name: `http://localhost:8081/api/v1/assets/allocations/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets%3Fstatus=http%253A%252F%252Fwww.google.com%252F&courseId=CS763-F26&labId=LAB-SEC&projectName=DAST+run&assetId=637647b7-76d9-449b-a339-42bff4784d55&page=0&size=20
  * Node Name: `http://localhost:8081/api/v1/assets/tickets (assetId,courseId,labId,page,projectName,size,status)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets/
  * Node Name: `http://localhost:8081/api/v1/assets/tickets/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82/
  * Node Name: `http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82/`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82/6212213348296170499
  * Node Name: `http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82/6212213348296170499`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets/6810653879467460748
  * Node Name: `http://localhost:8081/api/v1/assets/tickets/6810653879467460748`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/
  * Node Name: `http://localhost:8081/api/v1/assets/ ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/return
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/return ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/return
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/return ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/return/
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/return/ ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets
  * Node Name: `http://localhost:8081/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets/
  * Node Name: `http://localhost:8081/api/v1/assets/tickets/ ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82/allocate
  * Node Name: `http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82/allocate ()({allocatedBy})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82/allocate/
  * Node Name: `http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82/allocate/ ()({allocatedBy})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/computeMetadata/v1/
  * Node Name: `http://localhost:8081/computeMetadata/v1/ ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/latest/meta-data/
  * Node Name: `http://localhost:8081/latest/meta-data/ ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/metadata/instance
  * Node Name: `http://localhost:8081/metadata/instance ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/metadata/v1
  * Node Name: `http://localhost:8081/metadata/v1 ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/opc/v1/instance/
  * Node Name: `http://localhost:8081/opc/v1/instance/ ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/opc/v2/instance/
  * Node Name: `http://localhost:8081/opc/v2/instance/ ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/openstack/latest/meta_data.json
  * Node Name: `http://localhost:8081/openstack/latest/meta_data.json ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55 ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55 ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/ ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82
  * Node Name: `http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82 ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `400`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82
  * Node Name: `http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82 ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82/
  * Node Name: `http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82/ ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `404`
  * Other Info: ``


Instances: 47

### Solution



### Reference



#### CWE Id: [ 388 ](https://cwe.mitre.org/data/definitions/388.html)


#### WASC Id: 20

#### Source ID: 4

### [ Non-Storable Content ](https://www.zaproxy.org/docs/alerts/10049/)



##### Informational (Medium)

### Description

The response contents are not storable by caching components such as proxy servers. If the response does not contain sensitive, personal or user-specific information, it may benefit from being stored and cached, to improve performance.

* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55`
  * Method: `DELETE`
  * Parameter: ``
  * Attack: ``
  * Evidence: `DELETE `
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets
  * Node Name: `http://localhost:8081/api/v1/assets ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `201`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets
  * Node Name: `http://localhost:8081/api/v1/assets/tickets ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: `201`
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55 ()({name,category,totalStock,availableStock,status,departmentProgram,courseId,labId,voucherBalance,licenseKey,maxCheckoutDays})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `PUT `
  * Other Info: ``
* URL: http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82
  * Node Name: `http://localhost:8081/api/v1/assets/tickets/11964eef-41a4-4519-bf92-19cb05b65b82 ()({requesterName,requesterRole,courseId,labId,projectName,justification,items:[{assetId,quantity,voucherAmount}],status,reviewedBy,reviewNote})`
  * Method: `PUT`
  * Parameter: ``
  * Attack: ``
  * Evidence: `PUT `
  * Other Info: ``


Instances: 5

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

### [ Storable and Cacheable Content ](https://www.zaproxy.org/docs/alerts/10049/)



##### Informational (Medium)

### Description

The response contents are storable by caching components such as proxy servers, and may be retrieved directly from the cache, rather than from the origin server by the caching servers, in response to similar requests from other users. If the response data is sensitive, personal or user-specific, this may result in sensitive information being leaked. In some cases, this may even result in a user gaining complete control of the session of another user, depending on the configuration of the caching components in use in their environment. This is primarily an issue where "shared" caching servers such as "proxy" caches are configured on the local network. This configuration is typically found in corporate or educational environments, for instance.

* URL: http://localhost:8081/actuator/health
  * Node Name: `http://localhost:8081/actuator/health`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: ``
  * Other Info: `In the absence of an explicitly specified caching lifetime directive in the response, a liberal lifetime heuristic of 1 year was assumed. This is permitted by rfc7234.`
* URL: http://localhost:8081/api/v1/assets%3Fstatus=AVAILABLE&category=LAPTOP&departmentProgram=MET-CS&courseId=CS763-F26&labId=LAB-SEC&q=laptop&page=0&size=20
  * Node Name: `http://localhost:8081/api/v1/assets (category,courseId,departmentProgram,labId,page,q,size,status)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: ``
  * Other Info: `In the absence of an explicitly specified caching lifetime directive in the response, a liberal lifetime heuristic of 1 year was assumed. This is permitted by rfc7234.`
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: ``
  * Other Info: `In the absence of an explicitly specified caching lifetime directive in the response, a liberal lifetime heuristic of 1 year was assumed. This is permitted by rfc7234.`
* URL: http://localhost:8081/api/v1/assets/allocations%3FcourseId=CS763-F26&labId=LAB-SEC
  * Node Name: `http://localhost:8081/api/v1/assets/allocations (courseId,labId)`
  * Method: `GET`
  * Parameter: ``
  * Attack: ``
  * Evidence: ``
  * Other Info: `In the absence of an explicitly specified caching lifetime directive in the response, a liberal lifetime heuristic of 1 year was assumed. This is permitted by rfc7234.`
* URL: http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/return
  * Node Name: `http://localhost:8081/api/v1/assets/637647b7-76d9-449b-a339-42bff4784d55/return ()({allocationId})`
  * Method: `POST`
  * Parameter: ``
  * Attack: ``
  * Evidence: ``
  * Other Info: `In the absence of an explicitly specified caching lifetime directive in the response, a liberal lifetime heuristic of 1 year was assumed. This is permitted by rfc7234.`

Instances: Systemic


### Solution

Validate that the response does not contain sensitive, personal or user-specific information. If it does, consider the use of the following HTTP response headers, to limit, or prevent the content being stored and retrieved from the cache by another user:
Cache-Control: no-cache, no-store, must-revalidate, private
Pragma: no-cache
Expires: 0
This configuration directs both HTTP 1.0 and HTTP 1.1 compliant caching servers to not store the response, and to not retrieve the response (without validation) from the cache, in response to a similar request.

### Reference


* [ https://datatracker.ietf.org/doc/html/rfc7234 ](https://datatracker.ietf.org/doc/html/rfc7234)
* [ https://datatracker.ietf.org/doc/html/rfc7231 ](https://datatracker.ietf.org/doc/html/rfc7231)
* [ https://www.w3.org/Protocols/rfc2616/rfc2616-sec13.html ](https://www.w3.org/Protocols/rfc2616/rfc2616-sec13.html)


#### CWE Id: [ 524 ](https://cwe.mitre.org/data/definitions/524.html)


#### WASC Id: 13

#### Source ID: 3


