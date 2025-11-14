package stu.member.join;

import java.util.List; // 추가
import java.util.Map; // 추가


public interface JoinService {
    // 회원가입
    void insertMember(Map<String, Object> map) throws Exception;

    //회원가입 id중복체크
    int selectIdCheck(String MEMBER_ID) throws Exception;

    //회원가입 email중복체크
    int selectEmailCheck(String MEMBER_EMAIL) throws Exception;

    //이메일 인증
    public boolean send(String subject, String text, String from, String to, String filePath);

    // 주소 검색 결과 리스트 조회 (추가)
    List<Map<String, Object>> selectZipcodeList(Map<String, Object> map) throws Exception;
}