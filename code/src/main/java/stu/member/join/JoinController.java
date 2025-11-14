package stu.member.join;

import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import stu.common.common.CommandMap;


@Controller
public class JoinController {
    
    Logger log = Logger.getLogger(this.getClass());
    
    @Resource(name="joinService")
    private JoinService joinService;
    
    // 회원가입 폼
    @RequestMapping(value="/joinForm.do")
    public ModelAndView joinForm(CommandMap commandMap) throws Exception {
       ModelAndView mv = new ModelAndView("login/joinForm");
       return mv;
    }
    
    // 회원가입 처리
    @RequestMapping(value="/joinAction.do", method=RequestMethod.POST)
    public ModelAndView insertMember(CommandMap commandMap, HttpServletRequest request) throws Exception {
       ModelAndView mv = new ModelAndView("login/joinAction");
       
       // 이메일, SMS 수신 여부 (기존 로직)
       String email_agree = (String)commandMap.get("EMAIL_AGREE");
       String sms_agree = (String)commandMap.get("SMS_AGREE");
       if(email_agree == null) {
          email_agree = "0";
          commandMap.put("EMAIL_AGREE", email_agree);
          mv.addObject("EMAIL_AGREE",email_agree);
       }
       if(sms_agree == null) {
          sms_agree = "0";
          commandMap.put("SMS_AGREE", sms_agree);
          mv.addObject("SMS_AGREE",sms_agree);
       }
       
       // 이메일 처리 (기존 로직)
       String email = request.getParameter("MEMBER_EMAIL") + "@" + request.getParameter("MEMBER_EMAIL2");
       System.out.println("이메일 : "+email);
       if(request.getParameter("MEMBER_EMAIL2") == "") {
          email = request.getParameter("MEMBER_EMAIL");
       }
       commandMap.remove("MEMBER_EMAIL");
       commandMap.put("MEMBER_EMAIL", email);
       mv.addObject("MEMBER_EMAIL",email);
       
       // 생년월일 처리 (기존 로직)
       String birth = request.getParameter("MEMBER_BIRTH")
                 + request.getParameter("MEMBER_BIRTH2") 
                 + request.getParameter("MEMBER_BIRTH3");  
       commandMap.remove("MEMBER_BIRTH");
       commandMap.put("MEMBER_BIRTH", birth);
       mv.addObject("MEMBER_BIRTH",birth);
       
       // ★★★ 오류 발생 라인 제거: MEMBER_DATE 파라미터를 넘기지 않습니다. ★★★
       // commandMap.put("MEMBER_DATE", "sysdate"); // 이 라인이 삭제되었습니다.

       joinService.insertMember(commandMap.getMap());

        mv.addObject("MEMBER_NAME", commandMap.get("MEMBER_NAME")); 
        mv.addObject("MEMBER_ID", commandMap.get("MEMBER_ID"));
        mv.addObject("MEMBER_PW", commandMap.get("MEMBER_PW"));
        mv.addObject("MEMBER_PHONE", commandMap.get("MEMBER_PHONE"));
        mv.addObject("MEMBER_ZIPCODE", commandMap.get("MEMBER_ZIPCODE"));
        mv.addObject("MEMBER_ADDR1", commandMap.get("MEMBER_ADDR1"));
        mv.addObject("MEMBER_ADDR2", commandMap.get("MEMBER_ADDR2"));

       return mv;
    }

    //아이디 중복 체크
    @RequestMapping(value="/selectIdCheck.do", method=RequestMethod.GET)
    @ResponseBody
    public int selectIdCheck(@RequestParam("mem_userid") String mem_userid) throws Exception{
       
       int cnt = joinService.selectIdCheck(mem_userid);
       
       return cnt;
    }
    
    //이메일 중복 체크 - KMK 추가
    @RequestMapping(value="/selectEmailCheck.do", method=RequestMethod.GET)
    @ResponseBody
    public int selectEmailCheck(@RequestParam("user_email") String user_email) throws Exception{
       System.out.println("이메일 체크"+user_email);
       int cnt = joinService.selectEmailCheck(user_email);
       
       return cnt;
    }
    
    //이메일 인증-회원가입
    @RequestMapping(value = "/emailAuth.do", produces = "application/json")
    @ResponseBody
    public boolean sendMailAuth(HttpSession session, @RequestParam String user_email) {
        // ... (이메일 인증 로직) ...
        return joinService.send(subject, sb.toString(), "1teampjt@gmail.com", user_email, null);
    }
     
    //이메일 인증확인 - KMK 추가
    @RequestMapping(value = "/emailAuthCheck.do", produces = "application/json")
    @ResponseBody
    public ModelAndView emailAuth(HttpSession session, @RequestParam String joinCode) {
        ModelAndView mv = new ModelAndView("jsonView");
        String originalJoinCode = (String)session.getAttribute("joinCode");
        log.debug("originalJoinCode >>>>"+originalJoinCode +" & "+joinCode);
        if(originalJoinCode.equals(joinCode)) mv.addObject("result","complete");
        else mv.addObject("result","fail");
        
        return mv;
    }
    
    // 주소 검색 팝업 창 열기 (URL: /zipcodeSearchForm.do)
    @RequestMapping(value="/zipcodeSearchForm.do")
    public ModelAndView openZipcodeSearch(CommandMap commandMap) throws Exception{
        ModelAndView mv = new ModelAndView("/login/zipcodeSearch");
        return mv;
    }

    // 주소 검색 결과 리스트 조회 (URL: /selectZipcodeList.do)
    @RequestMapping(value="/selectZipcodeList.do", method=RequestMethod.POST)
    @ResponseBody
    public ModelAndView selectZipcodeList(CommandMap commandMap) throws Exception{
        ModelAndView mv = new ModelAndView("jsonView");
        List<Map<String,Object>> list = joinService.selectZipcodeList(commandMap.getMap());
        mv.addObject("list", list);
        return mv;
    }
}