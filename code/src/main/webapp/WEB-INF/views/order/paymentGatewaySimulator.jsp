<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %> 
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    
    <%-- 부모창(orderWrite.jsp)의 경로에 맞춰 /css/로 수정 --%>
    <link href="<c:url value='/css/bootstrap.min.css' />" rel="stylesheet">
    <title>결제 진행</title>
    
    <%-- [!! 핵심 수정 !!] 로컬 경로 대신 CDN 경로로 변경 --%>
    <script src="https://ajax.googleapis.com/ajax/libs/jquery/3.6.0/jquery.min.js"></script>
    <%-- 부모창(orderWrite.jsp)의 경로에 맞춰 /js/로 수정 --%>
    <script src="<c:url value='/js/bootstrap.bundle.min.js' />"></script> 
    
    <style>
        a {text-decoration: none; color: black;}
        a:hover {text-decoration: none;}
        body { background-color: #f8f9fa; }
    </style>
</head>
<body>

<nav class="navbar navbar-dark bg-dark">
    <div class="container-fluid">
        <span class="navbar-brand">결제</span>
    </div>
</nav>
<br>
<div class="container">
    <div class="row justify-content-center">
        <div class="card col-sm-8 mb-3">
            <div class="card-header">
                <b>주문 번호: ${orderInfo.ORDER_NO}</b>
            </div>
            <ul class="list-group list-group-flush">
                <li class="list-group-item">
                    <div class="form-group row">
                        <div class="col-sm-12 mt-2">
                            <input class="form-check-input" type="checkbox" value="" id="agreeall">
                            <label class="form-check-label" for="agreeall">
                                <b>전체 동의하기</b>
                            </label>
                        </div>
                        <div class="col-sm-12 mt-2">
                            <input class="form-check-input agree" type="checkbox" value="" id="agree1">
                            <label class="form-check-label" for="agree1" style="font-size: x-small;">
                                위 상품의 구매조건 확인 및 결제진행 동의
                            </label>
                        </div>
                        <div class="col-sm-12 mt-2">
                            <input class="form-check-input agree" type="checkbox" value="" id="agree2">
                            <label class="form-check-label" for="agree2" style="font-size: x-small;">
                                거래정보 제공 동의 (제공 받는 판매자 testore)
                            </label>
                        </div>
                    </div>
                </li>
            </ul>
        </div>
        
        <div class="card col-sm-4">
            <div class="card-header">
                총 결제금액
            </div>
            <ul class="list-group list-group-flush">
                <li class="list-group-item">
                    <h3><b>${orderInfo.ORDER_TOTAL_PAY_PRICE}</b> 원</h3>
                </li>
            </ul>
        </div>
    </div>
    <br>
    <div class="text-center">
        <button class="btn btn-dark col-3" id="paybtn" type="button" disabled>결제</button>
        <button class="btn btn-light col-3" id="nobtn" type="button">취소</button>
    </div>
    <br>
</div>

<%-- [!! 3. 스크립트 로직은 변경 없음 (이제 정상 동작할 것입니다) !!] --%>
<script>

$(document).ready(function () {
    
    // [결제] 버튼 클릭 시 - 주문완료 페이지로 이동
	$('#paybtn').off('click').on('click', function () {
	    // JSP 값 안전하게 문자열로 받기
	    var orderNo = '${orderInfo.ORDER_NO}';
	    
	    // 실제 프로젝트 매핑에 맞게 수정하세요.
	    // JSP 직접 호출형이면 "/order/orderfinish.jsp"
	    // Controller 매핑이면 "/order/orderFinish.do" 또는 "/order/paymentComplete.do"
	    var finishUrl = '<c:url value="/order/paymentComplete.do" />' + '?ORDER_NO=' + encodeURIComponent(orderNo);
	
	    // 부모창이 있으면 부모창에서 완료 페이지로 이동시키고 팝업 닫기
	    if (window.opener && !window.opener.closed) {
	        window.opener.location.href = finishUrl;
	        window.close();
	        return;
	    }
	    // 부모창이 없으면 현재 팝업에서 바로 이동
	    window.location.href = finishUrl;
	});

    // [취소] 버튼 클릭 시 (기존 핸들러 교체)
	// [취소] 버튼 클릭 시 (basket 이동 없이 닫기)
	$('#nobtn').off('click').on('click', function () {
	  // 1) 팝업 안에서 안내만 띄움
	  alert('결제를 취소하였습니다.');
	
	  // 2) (선택) 부모창에 콜백 있으면 호출만 시도 (없어도 무방)
	  try {
	    if (window.opener && !window.opener.closed && typeof window.opener.no === 'function') {
	      window.opener.no();
	    }
	  } catch (e) {}
	
	  // 3) 창 닫기 시도
	  window.close();
	
	  // 4) 팝업이 아니라 새 탭으로 열렸던 경우(브라우저 정책으로 close 실패) 폴백
	  setTimeout(function () {
	    if (!window.closed) {
	      // 스크립트로 닫기 불가하면 '되돌아가기'
	      if (history.length > 1) {
	        history.back();
	      } else if (window.opener && !window.opener.closed) {
	        window.opener.focus();
	      }
	    }
	  }, 100);
	});



    // 개별 동의 (agree1, agree2) 클릭 시
    $('.agree').click(function () {
        var allChecked = $('#agree1').prop('checked') && $('#agree2').prop('checked');
        $('#agreeall').prop('checked', allChecked);
        
        if (allChecked) {
            $('#paybtn').removeAttr('disabled');
        } else {
            $('#paybtn').attr('disabled', 'disabled');
        }
    });

    // '전체 동의' 체크박스 클릭 시
    $('#agreeall').click(function () {
        var isChecked = $(this).prop('checked');
        
        $('#agree1').prop('checked', isChecked);
        $('#agree2').prop('checked', isChecked);
        
        if (isChecked) {
            $('#paybtn').removeAttr('disabled');
        } else {
            $('#paybtn').attr('disabled', 'disabled');
        }
    });

});
</script>
</body>
</html>