<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %> 
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>주소 검색</title>
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script> 
<style>
    body { font-family: Arial, sans-serif; padding: 10px; }
    #searchArea { margin-bottom: 15px; }
    #zipcodeList { border-collapse: collapse; width: 100%; }
    #zipcodeList th, #zipcodeList td { border: 1px solid #ddd; padding: 8px; text-align: left; }
    #zipcodeList th { background-color: #f2f2f2; }
    .addrRow:hover { background-color: #ffe0b2; cursor: pointer; }
</style>
</head>
<body>

<h3>주소 검색</h3>

<div id="searchArea">
    <input type="text" id="searchKeyword" placeholder="도로명, 동/리 명칭 입력">
    <button onclick="searchZipcode()">검색</button>
</div>

<table id="zipcodeList">
    <thead>
        <tr>
            <th>우편번호</th>
            <th>도로명 주소 (ADDR1)</th>
            <th>동/리 명칭 (ADDR2)</th>
        </tr>
    </thead>
    <tbody>
        </tbody>
</table>

<script>
$(document).ready(function() {
    // 엔터키 입력 시 검색 실행
    $('#searchKeyword').keypress(function(e) {
        if (e.which == 13) {
            searchZipcode();
            return false; // 폼 제출 방지
        }
    });
});

// 주소 검색 함수 (Controller의 /selectZipcodeList.do 호출)
function searchZipcode() {
    var keyword = $('#searchKeyword').val().trim();
    
    // ★★★ 최종 수정: SQL 인젝션 진단을 위해 글자 수 제한 로직을 제거함 ★★★
    /*
    if (keyword.length < 2) {
        alert("검색어를 두 글자 이상 입력해주세요.");
        return;
    }
    */
    
    if (keyword.length === 0) { // 비어있을 경우 검색 요청은 보내도록 수정 (SI 진단 용도)
        // 경고창 대신 빈 검색어로 요청을 보냄
    }

    // ★★★ 최종 수정: DB 쿼리 오류 해결에 맞춰 검색어 앞뒤에 %를 붙여 전송 ★★★
    $.ajax({
        url: "/selectZipcodeList.do", // Controller에 추가한 URL
        type: "POST",
        dataType: "json",
        data: { searchKeyword: '%' + keyword + '%' }, // 검색어 앞뒤에 % 기호를 붙여서 전송
        success: function(response) {
            var list = response.list;
            var tbody = $('#zipcodeList tbody');
            tbody.empty(); // 기존 리스트 초기화

            if (list && list.length > 0) {
                $.each(list, function(index, item) {
                    var row = '<tr class="addrRow" data-zipcode="' + item.ZIPCODE + 
                              '" data-addr1="' + item.ADDR1 + 
                              '" data-addr2="' + item.ADDR2 + '">';
                    row += '<td>' + item.ZIPCODE + '</td>';
                    row += '<td>' + item.ADDR1 + '</td>';
                    row += '<td>' + item.ADDR2 + '</td>';
                    row += '</tr>';
                    tbody.append(row);
                });
                
                // 주소 선택 시 부모 창에 값 전달 이벤트 연결
                $('.addrRow').on('click', function() {
                    selectAddress(this);
                });
                
            } else {
                tbody.append('<tr><td colspan="3">검색 결과가 없습니다.</td></tr>');
            }
        },
        error: function(xhr, status, error) {
            alert("주소 검색 중 오류가 발생했습니다. (DB 연결 또는 SQL 구문 문제 확인 필요)");
            console.error("AJAX Error:", status, error);
        }
    });
}

// 주소 선택 시 부모 창 (회원가입 폼)에 값 전달
function selectAddress(rowElement) {
    var zipcode = $(rowElement).data('zipcode');
    var addr1 = $(rowElement).data('addr1');
    
    // 부모 창의 회원가입 폼 필드에 값 전달
    window.opener.$('#MEMBER_ZIPCODE').val(zipcode);
    window.opener.$('#MEMBER_ADDR1').val(addr1);
    
    // 이 팝업 창을 닫습니다.
    window.close();
}
</script>

</body>
</html>